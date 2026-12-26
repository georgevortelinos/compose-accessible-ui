import Shared
import SwiftUI

@main
struct LibraryExample: App {
    var body: some Scene {
        WindowGroup {
            // Compose handles the safe areas and the keyboard itself.
            LibraryScreen().ignoresSafeArea()
        }
    }
}

struct LibraryScreen: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        let options = ProcessInfo.processInfo.arguments
        return MainViewControllerKt.mainViewController(
            before: options.contains("before"),
            form: options.contains("form"),
            greek: options.contains("greek")
        )
    }

    func updateUIViewController(_ controller: UIViewController, context: Context) {}
}
