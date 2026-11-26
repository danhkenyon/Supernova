package net.minepact.supernova.api.scoreboard

import net.minepact.supernova.api.message.Message
import net.minepact.supernova.api.message.MessageBuilder
import net.minepact.supernova.api.player.User

class ScoreboardBuilder(
    var scoreboard: Scoreboard = Scoreboard()
) {
    var title: MessageBuilder = MessageBuilder()
    var weight: Int = 0
    var lines: MutableList<ScoreboardLine> = mutableListOf()
    var condition: (User) -> Boolean = { true }

    fun setTitle(title: String): ScoreboardBuilder {
        this.title.append(title)
        return this
    }

    fun setTitle(title: Message): ScoreboardBuilder {
        this.title.append(title)
        return this
    }

    fun setWeight(weight: Int): ScoreboardBuilder {
        this.weight = weight
        return this
    }

    fun addLine(id: Int = lines.size, text: String): ScoreboardBuilder {
        lines += ScoreboardLine(id, MessageBuilder().append(text).build())
        return this
    }

    fun addLine(id: Int = lines.size, text: Message): ScoreboardBuilder {
        lines += ScoreboardLine(id, text)
        return this
    }

    fun addLine(line: ScoreboardLine): ScoreboardBuilder {
        lines += line
        return this
    }

    fun setCondition(condition: User.() -> Boolean): ScoreboardBuilder {
        this.condition = condition
        return this
    }

    fun build(): Scoreboard {
        scoreboard.title = title.build()
        scoreboard.weight = weight
        scoreboard.lines = lines
        scoreboard.condition = condition
        return scoreboard
    }
}