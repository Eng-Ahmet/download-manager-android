import SwiftUI

public struct SettingsView: View {
    @AppStorage("pref_concurrent_downloads") private var maxConcurrent: Int = 3
    @AppStorage("pref_notifications_enabled") private var notificationsEnabled: Bool = true
    @State private var showingLicenseSheet = false

    private var storageLocation: String {
        let docs = FileManager.default.urls(for: .documentDirectory, in: .userDomainMask)[0]
        return docs.path
    }

    public var body: some View {
        NavigationView {
            Form {
                // Downloads Section
                Section(header: Text("Downloads & Storage")) {
                    Stepper(value: $maxConcurrent, in: 1...8) {
                        HStack {
                            Text("Concurrent Downloads")
                            Spacer()
                            Text("\(maxConcurrent)")
                                .foregroundColor(.secondary)
                        }
                    }

                    VStack(alignment: .leading, spacing: 4) {
                        Text("Default Storage Location")
                            .font(.body)
                        Text(storageLocation)
                            .font(.caption)
                            .foregroundColor(.secondary)
                            .lineLimit(2)
                    }
                }

                // Notifications Section
                Section(header: Text("Notifications & Clipboard")) {
                    Toggle("Show Transfer Alerts", isOn: $notificationsEnabled)
                    Toggle("Clipboard Link Detection", isOn: Binding(
                        get: { UserDefaults.standard.object(forKey: "pref_clipboard_detection") as? Bool ?? true },
                        set: { UserDefaults.standard.set($0, forKey: "pref_clipboard_detection") }
                    ))
                }

                // About & Legal Section
                Section(header: Text("About & Legal")) {
                    HStack {
                        Image(systemName: "info.circle")
                            .foregroundColor(MDMTheme.electricBlue)
                        Text("MDM Mobile (Hwai Edition)")
                        Spacer()
                        Text("v0.5.2")
                            .foregroundColor(.secondary)
                    }

                    Link(destination: URL(string: "https://github.com/Hwai-technology/download-manager-android")!) {
                        HStack {
                            Image(systemName: "link")
                                .foregroundColor(MDMTheme.electricBlue)
                            Text("Source Code (Hwai Technology)")
                            Spacer()
                            Image(systemName: "arrow.up.right.square")
                                .font(.caption)
                                .foregroundColor(.secondary)
                        }
                    }

                    Link(destination: URL(string: "https://github.com/anefzaoui/misterdownloadmanager")!) {
                        HStack {
                            Image(systemName: "arrow.triangle.branch")
                                .foregroundColor(MDMTheme.electricBlue)
                            Text("Upstream Core Project (anefzaoui)")
                            Spacer()
                            Image(systemName: "arrow.up.right.square")
                                .font(.caption)
                                .foregroundColor(.secondary)
                        }
                    }

                    Button(action: { showingLicenseSheet = true }) {
                        HStack {
                            Image(systemName: "doc.text")
                                .foregroundColor(MDMTheme.electricBlue)
                            Text("License & Copyright Notices (GPLv3+)")
                            Spacer()
                            Image(systemName: "chevron.right")
                                .font(.caption2)
                                .foregroundColor(.secondary)
                        }
                    }
                }
            }
            .navigationTitle("Settings")
            .sheet(isPresented: $showingLicenseSheet) {
                LicenseDetailSheet()
            }
        }
    }
}

struct LicenseDetailSheet: View {
    @Environment(\.presentationMode) var presentationMode

    private let licenseSummary = """
    MDM Mobile — Mister Download Manager (Hwai Edition)
    ====================================================
    Independent mobile derivative work (modified Nov–Dec 2026).
    Not affiliated with or endorsed by the upstream author.

    Copyright (c) 2026 Hwai Technology (Eng. Ahmet Asaad Hammoud, Eng. Maya)
      Native Android/iOS apps, crates/mobile FFI, Playlist Manager,
      Video Metadata Extraction, and Built-in Speed Test.
      Source: https://github.com/Hwai-technology/download-manager-android

    Copyright (c) 2026 Ahmed Nefzaoui
      Upstream Core Engine (derived from Mister Download Manager v0.5.2).
      Upstream: https://github.com/anefzaoui/misterdownloadmanager

    Licensed under the GNU General Public License, version 3 or later (GPL-3.0-or-later).
    This program comes with ABSOLUTELY NO WARRANTY.

    ----------------------------------------------------
    GNU GENERAL PUBLIC LICENSE
    Version 3, 29 June 2007

    Copyright (C) 2007 Free Software Foundation, Inc. <https://fsf.org/>
    Everyone is permitted to copy and distribute verbatim copies
    of this license document, but changing it is not allowed.

    The GNU General Public License is a free, copyleft license for software and other kinds of works.
    It guarantees your freedom to share and change all versions of a program--to make sure it remains free software for all its users.

    Full license text available at:
    https://www.gnu.org/licenses/gpl-3.0.en.html
    """

    var body: some View {
        NavigationView {
            ScrollView {
                Text(licenseSummary)
                    .font(.system(.footnote, design: .monospaced))
                    .padding(16)
            }
            .navigationTitle("License (GPLv3)")
            .toolbar {
                ToolbarItem(placement: .confirmationAction) {
                    Button("Close") {
                        presentationMode.wrappedValue.dismiss()
                    }
                }
            }
        }
    }
}
