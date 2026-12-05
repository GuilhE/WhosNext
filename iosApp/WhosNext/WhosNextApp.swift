import SwiftUI
import WhosNextShared

@main
struct WhosNextApp: App {
    init() {
        KmpInstancesProvider.shared.initKoin()
    }

    var body: some Scene {
        WindowGroup {
            MainScreen()
            // .onAppear() { FontResources.printFontNames() }
        }
    }
}
