//! Metadata and direct media stream inspection for mobile clients.
//! Probes direct HTTP/HTTPS media files and inspects OpenGraph / HTML5 `<video>` tags
//! for real, directly playable media stream URLs. Never fabricates placeholder format
//! choices without an actual downloadable media URL.

use serde::{Deserialize, Serialize};
use url::Url;

/// Format choice available for a downloadable media stream.
#[derive(Clone, Debug, Serialize, Deserialize, PartialEq)]
pub struct MobileFormatChoice {
    pub id: String,
    pub label: String,
    pub ext: String,
    pub resolution: Option<String>,
    pub width: Option<u32>,
    pub height: Option<u32>,
    pub video_codec: Option<String>,
    pub audio_codec: Option<String>,
    pub is_video: bool,
    pub is_audio: bool,
    pub size_bytes: Option<u64>,
    pub bitrate_kbps: Option<u32>,
    pub fps: Option<f64>,
    pub download_url: Option<String>,
}

/// Extracted video or media metadata snapshot.
#[derive(Clone, Debug, Serialize, Deserialize, PartialEq)]
pub struct MobileVideoMetadata {
    pub url: String,
    pub title: String,
    pub video_id: Option<String>,
    pub uploader: Option<String>,
    pub duration_secs: Option<f64>,
    pub thumbnail_url: Option<String>,
    pub formats: Vec<MobileFormatChoice>,
    pub direct_file: bool,
}

#[derive(Deserialize)]
struct OEmbedResponse {
    title: Option<String>,
    author_name: Option<String>,
    thumbnail_url: Option<String>,
}

const VIDEO_EXTS: &[&str] = &["mp4", "mkv", "webm", "mov", "avi", "m4v", "3gp", "flv", "ts"];
const AUDIO_EXTS: &[&str] = &["mp3", "m4a", "aac", "ogg", "opus", "wav", "flac"];

fn is_protected_streaming_host(host_norm: &str) -> bool {
    host_norm == "youtube.com"
        || host_norm.ends_with(".youtube.com")
        || host_norm == "youtu.be"
        || host_norm == "youtube-nocookie.com"
        || host_norm.ends_with(".youtube-nocookie.com")
        || host_norm == "googlevideo.com"
        || host_norm.ends_with(".googlevideo.com")
}

fn extension_from_url(url: &Url) -> Option<String> {
    let seg = url.path_segments()?.next_back()?;
    let ext = seg.rsplit_once('.')?.1.to_lowercase();
    if ext.is_empty() || ext.len() > 8 {
        None
    } else {
        Some(ext)
    }
}

fn stem_from_url(url: &Url) -> String {
    let raw = url
        .path_segments()
        .and_then(|mut p| p.next_back())
        .filter(|s| !s.is_empty())
        .unwrap_or("download");
    let stem = raw.rsplit_once('.').map(|(s, _)| s).unwrap_or(raw);
    if stem.is_empty() {
        "download".to_string()
    } else {
        stem.to_string()
    }
}

fn ext_from_content_type(ct: &str) -> Option<&'static str> {
    let mime = ct.split(';').next().unwrap_or("").trim().to_lowercase();
    match mime.as_str() {
        "video/mp4" => Some("mp4"),
        "video/webm" => Some("webm"),
        "video/x-matroska" => Some("mkv"),
        "video/quicktime" => Some("mov"),
        "video/x-msvideo" => Some("avi"),
        "video/3gpp" => Some("3gp"),
        "audio/mpeg" => Some("mp3"),
        "audio/mp4" | "audio/x-m4a" => Some("m4a"),
        "audio/aac" => Some("aac"),
        "audio/ogg" => Some("ogg"),
        "audio/wav" | "audio/x-wav" => Some("wav"),
        "audio/flac" => Some("flac"),
        _ => None,
    }
}

fn build_direct_metadata(
    url_str: &str,
    parsed_url: &Url,
    content_type: &str,
    content_len: Option<u64>,
    title_override: Option<String>,
    uploader: Option<String>,
    thumbnail_url: Option<String>,
) -> Option<MobileVideoMetadata> {
    let mime = content_type.split(';').next().unwrap_or("").trim().to_lowercase();
    let url_ext = extension_from_url(parsed_url);

    let is_html = mime == "text/html" || mime == "application/xhtml+xml";
    if is_html {
        return None;
    }

    let is_video = mime.starts_with("video/")
        || url_ext.as_deref().is_some_and(|e| VIDEO_EXTS.contains(&e));
    let is_audio = mime.starts_with("audio/")
        || url_ext.as_deref().is_some_and(|e| AUDIO_EXTS.contains(&e));
    let is_binary_file = !mime.is_empty()
        && !mime.starts_with("text/")
        && (mime == "application/octet-stream"
            || mime.starts_with("application/")
            || mime.starts_with("image/"));

    if !is_video && !is_audio && !is_binary_file {
        return None;
    }

    let ext = ext_from_content_type(&mime)
        .map(|s| s.to_string())
        .or(url_ext)
        .unwrap_or_else(|| {
            if is_audio {
                "mp3".to_string()
            } else if is_video {
                "mp4".to_string()
            } else {
                "bin".to_string()
            }
        });

    let title = title_override
        .filter(|t| !t.trim().is_empty())
        .unwrap_or_else(|| stem_from_url(parsed_url));

    let label = if is_video {
        format!("Direct Video Stream ({})", ext.to_uppercase())
    } else if is_audio {
        format!("Direct Audio Stream ({})", ext.to_uppercase())
    } else {
        format!("Direct File ({})", ext.to_uppercase())
    };

    let formats = if is_video || is_audio {
        vec![MobileFormatChoice {
            id: "direct_source".to_string(),
            label,
            resolution: None,
            width: None,
            height: None,
            ext,
            video_codec: if is_video { Some("Source".to_string()) } else { None },
            audio_codec: Some("Source".to_string()),
            is_video,
            is_audio: true,
            size_bytes: content_len,
            bitrate_kbps: None,
            fps: None,
            download_url: Some(url_str.to_string()),
        }]
    } else {
        vec![]
    };

    Some(MobileVideoMetadata {
        url: url_str.to_string(),
        title,
        video_id: None,
        uploader,
        duration_secs: None,
        thumbnail_url,
        formats,
        direct_file: true,
    })
}

/// Extracts real metadata synchronously using HTTP header probing and HTML direct media inspection.
pub fn extract_metadata_sync(url_str: &str) -> Result<MobileVideoMetadata, String> {
    if !url_str.starts_with("http://") && !url_str.starts_with("https://") {
        return Err("Invalid URL scheme; expected http or https".to_string());
    }

    let parsed_url = Url::parse(url_str).map_err(|e| e.to_string())?;
    let host = parsed_url.host_str().unwrap_or("").to_lowercase();
    let host_norm = host.strip_prefix("www.").unwrap_or(&host);

    let rt = tokio::runtime::Builder::new_current_thread()
        .enable_all()
        .build()
        .map_err(|e| e.to_string())?;

    rt.block_on(async {
        let client = reqwest::Client::builder()
            .timeout(std::time::Duration::from_secs(8))
            .user_agent("Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36")
            .build()
            .map_err(|e| e.to_string())?;

        // 1. Protected streaming platforms (e.g., YouTube):
        // Do NOT fabricate fake MP4 format choices or download the HTML page as .mp4.
        if is_protected_streaming_host(host_norm) {
            let video_id = if host_norm == "youtu.be" {
                parsed_url.path_segments().and_then(|mut p| p.next()).map(|s| s.to_string())
            } else {
                parsed_url.query_pairs().find(|(k, _)| k == "v").map(|(_, v)| v.into_owned())
            };

            let mut title = video_id
                .as_deref()
                .map(|id| format!("YouTube Video {id}"))
                .unwrap_or_else(|| "YouTube Video".to_string());
            let mut uploader = None;
            let mut thumbnail_url = None;

            let oembed_url = format!(
                "https://www.youtube.com/oembed?url={}&format=json",
                urlencoding_encode(url_str)
            );
            if let Ok(resp) = client.get(&oembed_url).send().await {
                if let Ok(oembed) = resp.json::<OEmbedResponse>().await {
                    if let Some(t) = oembed.title.filter(|t| !t.trim().is_empty()) {
                        title = t;
                    }
                    uploader = oembed.author_name;
                    thumbnail_url = oembed.thumbnail_url;
                }
            }

            return Ok(MobileVideoMetadata {
                url: url_str.to_string(),
                title,
                video_id,
                uploader,
                duration_secs: None,
                thumbnail_url,
                formats: Vec::new(),
                direct_file: false,
            });
        }

        // 2. Direct Media / File Probe via HEAD (fallback to 1-byte Range GET if HEAD is rejected)
        let probe_headers = match client.head(url_str).send().await {
            Ok(resp) if resp.status().is_success() => Some(resp.headers().clone()),
            _ => match client
                .get(url_str)
                .header(reqwest::header::RANGE, "bytes=0-0")
                .send()
                .await
            {
                Ok(resp) if resp.status().is_success() || resp.status().as_u16() == 206 => {
                    Some(resp.headers().clone())
                }
                _ => None,
            },
        };

        if let Some(headers) = probe_headers {
            let content_type = headers
                .get(reqwest::header::CONTENT_TYPE)
                .and_then(|v| v.to_str().ok())
                .unwrap_or("")
                .to_string();

            let content_len = headers
                .get(reqwest::header::CONTENT_LENGTH)
                .and_then(|v| v.to_str().ok())
                .and_then(|v| v.parse::<u64>().ok())
                .filter(|&len| len > 1);

            if let Some(direct) = build_direct_metadata(
                url_str,
                &parsed_url,
                &content_type,
                content_len,
                None,
                None,
                None,
            ) {
                return Ok(direct);
            }
        }

        // 3. HTML Page Inspection: look for REAL direct media URLs (<video src>, <source src>, og:video:url)
        if let Ok(resp) = client.get(url_str).send().await {
            let ct = resp
                .headers()
                .get(reqwest::header::CONTENT_TYPE)
                .and_then(|v| v.to_str().ok())
                .unwrap_or("")
                .to_lowercase();

            if ct.contains("text/html") || ct.contains("application/xhtml") {
                if let Ok(html) = resp.text().await {
                    let og_title = extract_meta_tag(&html, "og:title")
                        .or_else(|| extract_tag_content(&html, "title"))
                        .map(|t| t.trim().to_string())
                        .filter(|t| !t.is_empty());
                    let og_image = extract_meta_tag(&html, "og:image");
                    let og_desc = extract_meta_tag(&html, "og:description");

                    if let Some(media_url) = extract_direct_media_url(&html, &parsed_url) {
                        if let Ok(media_parsed) = Url::parse(&media_url) {
                            let media_ct = match client.head(&media_url).send().await {
                                Ok(r) if r.status().is_success() => r
                                    .headers()
                                    .get(reqwest::header::CONTENT_TYPE)
                                    .and_then(|v| v.to_str().ok())
                                    .unwrap_or("")
                                    .to_string(),
                                _ => String::new(),
                            };
                            if let Some(direct) = build_direct_metadata(
                                &media_url,
                                &media_parsed,
                                &media_ct,
                                None,
                                og_title.clone(),
                                og_desc.clone(),
                                og_image.clone(),
                            ) {
                                return Ok(direct);
                            }
                        }
                    }

                    // HTML page with no direct media stream found: report honestly (direct_file = false, formats = [])
                    return Ok(MobileVideoMetadata {
                        url: url_str.to_string(),
                        title: og_title.unwrap_or_else(|| stem_from_url(&parsed_url)),
                        video_id: None,
                        uploader: og_desc,
                        duration_secs: None,
                        thumbnail_url: og_image,
                        formats: Vec::new(),
                        direct_file: false,
                    });
                }
            }
        }

        // 4. Generic Fallback (probe failed or unknown non-direct link)
        Ok(MobileVideoMetadata {
            url: url_str.to_string(),
            title: stem_from_url(&parsed_url),
            video_id: None,
            uploader: None,
            duration_secs: None,
            thumbnail_url: None,
            formats: Vec::new(),
            direct_file: false,
        })
    })
}

/// Attempts to locate a genuine direct media file URL inside an HTML document.
fn extract_direct_media_url(html: &str, base_url: &Url) -> Option<String> {
    let candidates = [
        extract_meta_tag(html, "og:video:secure_url"),
        extract_meta_tag(html, "og:video:url"),
        extract_meta_tag(html, "og:video"),
        extract_tag_attr(html, "source", "src"),
        extract_tag_attr(html, "video", "src"),
    ];

    for cand in candidates.into_iter().flatten() {
        let trimmed = cand.trim();
        if trimmed.is_empty() {
            continue;
        }
        let resolved = match base_url.join(trimmed) {
            Ok(u) => u,
            Err(_) => continue,
        };
        if resolved.scheme() != "http" && resolved.scheme() != "https" {
            continue;
        }
        if let Some(ext) = extension_from_url(&resolved) {
            if VIDEO_EXTS.contains(&ext.as_str()) || AUDIO_EXTS.contains(&ext.as_str()) {
                return Some(resolved.to_string());
            }
        }
    }
    None
}

fn extract_tag_attr(html: &str, tag: &str, attr: &str) -> Option<String> {
    let lower = html.to_lowercase();
    let tag_needle = format!("<{}", tag);
    let mut search_from = 0;

    while let Some(rel_idx) = lower[search_from..].find(&tag_needle) {
        let tag_start = search_from + rel_idx;
        let tag_end = lower[tag_start..].find('>')? + tag_start;
        let tag_slice = &html[tag_start..=tag_end];
        let tag_lower = &lower[tag_start..=tag_end];

        for quote in ['"', '\''] {
            let attr_needle = format!("{}={}", attr, quote);
            if let Some(a_idx) = tag_lower.find(&attr_needle) {
                let val_start = a_idx + attr_needle.len();
                if let Some(val_end) = tag_slice[val_start..].find(quote) {
                    let val = &tag_slice[val_start..val_start + val_end];
                    return Some(html_escape::decode_html_entities(val));
                }
            }
        }
        search_from = tag_end + 1;
    }
    None
}

fn urlencoding_encode(s: &str) -> String {
    let mut encoded = String::new();
    for b in s.bytes() {
        match b {
            b'a'..=b'z' | b'A'..=b'Z' | b'0'..=b'9' | b'-' | b'_' | b'.' | b'~' => {
                encoded.push(b as char);
            }
            _ => {
                encoded.push_str(&format!("%{:02X}", b));
            }
        }
    }
    encoded
}

fn extract_meta_tag(html: &str, property: &str) -> Option<String> {
    let pattern = format!("property=\"{}\" content=\"", property);
    if let Some(idx) = html.find(&pattern) {
        let rest = &html[idx + pattern.len()..];
        if let Some(end_idx) = rest.find('"') {
            return Some(html_escape::decode_html_entities(&rest[..end_idx]));
        }
    }
    None
}

fn extract_tag_content(html: &str, tag: &str) -> Option<String> {
    let open = format!("<{}>", tag);
    let close = format!("</{}>", tag);
    if let Some(start) = html.find(&open) {
        let rest = &html[start + open.len()..];
        if let Some(end) = rest.find(&close) {
            return Some(html_escape::decode_html_entities(&rest[..end]));
        }
    }
    None
}

mod html_escape {
    pub fn decode_html_entities(s: &str) -> String {
        s.replace("&quot;", "\"")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn extracts_direct_mp4_from_html_video_tag() {
        let base = Url::parse("https://example.com/watch/demo").unwrap();
        let html = r#"<html><body><video><source src="/media/clip.mp4" type="video/mp4"></video></body></html>"#;
        let found = extract_direct_media_url(html, &base);
        assert_eq!(found.as_deref(), Some("https://example.com/media/clip.mp4"));
    }

    #[test]
    fn rejects_html_content_type_as_direct_media() {
        let url = Url::parse("https://example.com/video.mp4").unwrap();
        assert!(build_direct_metadata("https://example.com/video.mp4", &url, "text/html; charset=utf-8", Some(4096), None, None, None).is_none());
    }

    #[test]
    fn recognizes_protected_youtube_hosts() {
        assert!(is_protected_streaming_host("youtube.com"));
        assert!(is_protected_streaming_host("m.youtube.com"));
        assert!(is_protected_streaming_host("youtu.be"));
        assert!(!is_protected_streaming_host("example.com"));
    }
}
