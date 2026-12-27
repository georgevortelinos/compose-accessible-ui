import XCTest

/// Walks through a page with VoiceOver and prints what it says. Started by listen-ios.sh.
final class ListenTest: XCTestCase {
    @MainActor
    func testListen() throws {
        let given = ProcessInfo.processInfo.environment
        let app = XCUIApplication(bundleIdentifier: given["APP"] ?? "example.library")
        app.launchArguments = (given["PAGE"] ?? "").split(separator: " ").map(String.init)
        app.launch()
        let voiceOver = XCUIDevice.shared.voiceOverService
        try voiceOver.enable()
        defer { try? voiceOver.disable() }

        let button = given["PRESS"] ?? ""
        print("SAYS \(try voiceOver.currentSpeech().utterance)")
        var last = "", same = 0
        for _ in 0..<60 {
            // Nothing is said when there is nothing left to move to.
            guard let said = try? voiceOver.moveForward().utterance else { break }
            // At the end of the page, VoiceOver stays on the last item and repeats it.
            same = said == last ? same + 1 : 0
            if same == 2 { break }
            last = said
            if same == 0 { print("SAYS \(said)") }
            if !button.isEmpty, said.contains(button) { break }
        }
        if button.isEmpty { return }

        NSLog("LISTEN press")
        // The label and not only the identifier, because long names are not found as identifiers.
        app.descendants(matching: .any).matching(NSPredicate(format: "label CONTAINS %@", button))
            .allElementsBoundByIndex.last?.doubleTap()
        sleep(4)
        NSLog("LISTEN next")
        _ = try? voiceOver.moveForward()
        sleep(1)
        NSLog("LISTEN end")
    }
}
