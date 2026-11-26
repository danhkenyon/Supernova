package net.minepact.supernova.api.message.adapter

import me.clip.placeholderapi.PlaceholderAPI
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.event.ClickEvent
import net.kyori.adventure.text.event.HoverEvent
import net.kyori.adventure.text.format.TextColor
import net.kyori.adventure.text.format.TextDecoration
import net.minepact.supernova.api.message.Message
import net.minepact.supernova.api.message.MessageSegment
import net.minepact.supernova.api.message.action.ClickType
import net.minepact.supernova.api.message.action.MessageAction
import net.minepact.supernova.api.message.parser.MessageParser
import org.bukkit.entity.Player

object PAPIAdventureAdapter {

    private val parser = MessageParser()

    fun convert(message: Message, player: Player? = null): Component =
        message.segments.fold(Component.empty()) { result, segment ->
            result.append(convert(segment, player))
        }

    private fun resolve(text: String, player: Player?): String =
        player?.let { PlaceholderAPI.setPlaceholders(it, text) } ?: text

    private fun convert(
        segment: MessageSegment,
        player: Player?
    ): Component {
        // Resolve placeholders BEFORE parsing formatting.
        val resolvedText = resolve(segment.text, player)

        // Parse both original formatting and placeholder formatting.
        val parsedSegments = parser.parse(resolvedText)

        var component = parsedSegments.fold(Component.empty()) { result, parsed ->
            result.append(
                applyStyle(
                    Component.text(parsed.text),
                    segment,
                    parsed
                )
            )
        }

        segment.actions.forEach { action ->
            component = when (action) {
                is MessageAction.Hover -> component.hoverEvent(
                    HoverEvent.showText(parseToComponent(action.text, player))
                )

                is MessageAction.Click -> {
                    val value = resolve(action.value, player)

                    val event = when (action.type) {
                        ClickType.RUN_COMMAND -> ClickEvent.runCommand(value)
                        ClickType.SUGGEST_COMMAND -> ClickEvent.suggestCommand(value)
                        ClickType.OPEN_URL -> ClickEvent.openUrl(value)
                        ClickType.COPY_TO_CLIPBOARD -> ClickEvent.copyToClipboard(value)
                    }

                    component.clickEvent(event)
                }
            }
        }

        return component
    }

    private fun applyStyle(
        component: Component,
        original: MessageSegment,
        parsed: MessageSegment
    ): Component {
        val base = original.style
        val parsedStyle = parsed.style

        var result = component

        // Parsed colours take priority over the original segment colour.
        val colour = parsedStyle.color ?: base.color

        colour?.let {
            result = result.color(
                TextColor.color(it.red, it.green, it.blue)
            )
        }

        // Preserve formatting from both styles.
        result = result.decoration(
            TextDecoration.BOLD,
            parsedStyle.bold || base.bold
        )

        result = result.decoration(
            TextDecoration.ITALIC,
            parsedStyle.italic || base.italic
        )

        result = result.decoration(
            TextDecoration.UNDERLINED,
            parsedStyle.underline || base.underline
        )

        result = result.decoration(
            TextDecoration.STRIKETHROUGH,
            parsedStyle.strikethrough || base.strikethrough
        )

        result = result.decoration(
            TextDecoration.OBFUSCATED,
            parsedStyle.obfuscated || base.obfuscated
        )

        return result
    }

    private fun parseToComponent(
        text: String,
        player: Player?
    ): Component {
        val resolvedText = resolve(text, player)

        return parser.parse(resolvedText).fold(Component.empty()) { result, parsed ->
            result.append(
                applyStyle(
                    Component.text(parsed.text),
                    parsed,
                    parsed
                )
            )
        }
    }
}
