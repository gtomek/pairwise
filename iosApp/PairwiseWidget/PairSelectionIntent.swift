import AppIntents
import WidgetKit
import Networking

/// Currencies and appearance options for one home-screen widget instance.
enum WidgetAppearance: String, AppEnum, CaseIterable {
    case system
    case dark
    case light

    static var typeDisplayRepresentation: TypeDisplayRepresentation = "widget.intent.appearance"

    static var caseDisplayRepresentations: [WidgetAppearance: DisplayRepresentation] = [
        .system: DisplayRepresentation(title: "widget.intent.appearance.system"),
        .dark: DisplayRepresentation(title: "widget.intent.appearance.dark"),
        .light: DisplayRepresentation(title: "widget.intent.appearance.light"),
    ]
}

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

/// Lets each widget instance choose its own base and quote currency and appearance.
struct PairSelectionIntent: WidgetConfigurationIntent {
    static var title: LocalizedStringResource = "widget.intent.title"
    static var description = IntentDescription("widget.intent.description")

    @Parameter(title: "widget.intent.from")
    var base: CurrencyEntity?

    @Parameter(title: "widget.intent.to")
    var quote: CurrencyEntity?

    @Parameter(title: "widget.intent.appearance")
    var appearance: WidgetAppearance?

    @Parameter(title: "widget.intent.show_week_change")
    var showWeekChange: Bool?

    static var parameterSummary: some ParameterSummary {
        Switch(.widgetFamily) {
            Case(.systemSmall) {
                Summary {
                    \.$base
                    \.$quote
                    \.$appearance
                }
            }
            Case([.accessoryRectangular, .accessoryCircular]) {
                Summary {
                    \.$base
                    \.$quote
                }
            }
            DefaultCase {
                Summary {
                    \.$base
                    \.$quote
                    \.$appearance
                    \.$showWeekChange
                }
            }
        }
    }
}
