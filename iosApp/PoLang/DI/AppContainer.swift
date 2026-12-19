import SwiftUI

@MainActor
final class AppContainer: ObservableObject {
    @Published var beautyParams = BeautyRenderer.Params()
}
