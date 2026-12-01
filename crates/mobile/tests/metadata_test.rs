use mdm_mobile::metadata::*;

#[test]
fn test_video_metadata_extraction_real_urls() {
    // 1. Protected streaming page (YouTube): extracts title/video_id, never fabricates fake MP4 download URLs
    let yt_url = "https://www.youtube.com/watch?v=dQw4w9WgXcQ";
    let yt_res = extract_metadata_sync(yt_url);
    assert!(
        yt_res.is_ok(),
        "YouTube metadata extraction failed: {:?}",
        yt_res
    );
    let yt_meta = yt_res.unwrap();
    assert!(
        yt_meta.title.contains("Rick Astley")
            || yt_meta.title.contains("Never Gonna Give You Up")
            || yt_meta.title.contains("dQw4w9WgXcQ"),
        "Unexpected title: {}",
        yt_meta.title
    );
    assert_eq!(yt_meta.video_id, Some("dQw4w9WgXcQ".to_string()));
    assert!(
        !yt_meta.direct_file,
        "YouTube watch page must not be marked as a direct downloadable file"
    );
    assert!(
        yt_meta.formats.is_empty(),
        "Must not fabricate placeholder formats without real download_url"
    );

    // 2. Non-direct HTML page must never fabricate fake formats
    let html_url = "https://example.com/videos/sample_presentation.mp4";
    let html_res = extract_metadata_sync(html_url);
    assert!(html_res.is_ok());
    let html_meta = html_res.unwrap();
    assert!(!html_meta.direct_file);
    assert!(html_meta.formats.iter().all(|f| f.download_url.is_some()));
}
