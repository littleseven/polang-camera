import SwiftUI
import UIKit

@main
struct PoLangCameraApp: App {
    @StateObject private var container = AppContainer()

    var body: some Scene {
        WindowGroup {
            CameraPreviewView(
                onGalleryTap: openPhotos,
                isActive: true,
            )
            .environmentObject(container)
        }
    }

    private func openPhotos() {
        guard let url = URL(string: "photos-redirect://") else { return }
        UIApplication.shared.open(url)
    }
}
