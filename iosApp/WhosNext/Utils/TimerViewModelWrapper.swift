import Combine
import WhosNextShared

@MainActor
final class TimerViewModelWrapper: ObservableObject {
    private nonisolated(unsafe) let delegate: TimerViewModelProtocol
    private var observationTask: Task<Void, Never>?

    @Published var uiState: TimerUiState

    init(delegate: TimerViewModelProtocol) {
        self.delegate = delegate
        uiState = delegate.uiState.value
    }

    func startObserving() {
        observationTask?.cancel()
        observationTask = Task { @MainActor [weak self, delegate] in
            do {
                for try await state in delegate.uiState.asAsyncSequence() {
                    guard let self else {
                        return
                    }
                    uiState = state
                }
            } catch {
                print("Error observing uiState: \(error)")
            }
        }
    }

    func settingTime() { delegate.settingTime() }
    func setTime(seconds: Int32) { delegate.setTime(seconds: seconds) }
    func start() { delegate.start() }
    func pause() { delegate.pause() }
    func stop() { delegate.stop() }
    func reset() { delegate.reset() }

    deinit {
        observationTask?.cancel()
        delegate.dispose()
    }
}
