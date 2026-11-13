import AppIntents
import WidgetKit
import Networking

/// A currency option in the widget configuration sheet.
struct CurrencyEntity: AppEntity, Identifiable {
    static var typeDisplayRepresentation: TypeDisplayRepresentation = "Currency"
    static var defaultQuery = CurrencyQuery()

    let id: String

    var displayRepresentation: DisplayRepresentation {
        DisplayRepresentation(title: "\(id)")
    }
}

/// Supplies the built-in widget currency list to the intent configuration UI.
struct CurrencyQuery: EntityQuery {
    func entities(for identifiers: [String]) async throws -> [CurrencyEntity] {
        let codes = Set(WidgetRates.shared.currencies().map(\.code))
        return identifiers.filter { codes.contains($0) }.map { CurrencyEntity(id: $0) }
    }

    func suggestedEntities() async throws -> [CurrencyEntity] {
        WidgetRates.shared.currencies().map { CurrencyEntity(id: $0.code) }
    }
}

/// Lets each widget instance choose its own base and quote currency.
struct PairSelectionIntent: WidgetConfigurationIntent {
    static var title: LocalizedStringResource = "widget.intent.title"
    static var description = IntentDescription("widget.intent.description")

    @Parameter(title: "widget.intent.from")
    var base: CurrencyEntity?

    @Parameter(title: "widget.intent.to")
    var quote: CurrencyEntity?
}
