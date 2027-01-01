package com.example.data

import kotlin.random.Random

data class SlashCommandSpec(
    val command: String,
    val usage: String,
    val description: String,
)

object SlashCommandProcessor {
    val commands = listOf(
        SlashCommandSpec("/shrug", "/shrug [text]", "Appends ¯\\_(ツ)_/¯ to your message"),
        SlashCommandSpec("/tableflip", "/tableflip [text]", "Appends (╯°□°）╯︵ ┻━┻ to your message"),
        SlashCommandSpec("/unflip", "/unflip [text]", "Appends ┬─┬ノ( º _ ºノ) to your message"),
        SlashCommandSpec("/lenny", "/lenny [text]", "Appends ( ͡° ͜ʖ ͡°) to your message"),
        SlashCommandSpec("/me", "/me <action>", "Displays your action in italics"),
        SlashCommandSpec("/spoiler", "/spoiler <text>", "Wraps your message in a hidden spoiler tag"),
        SlashCommandSpec("/coinflip", "/coinflip", "Flips a fair coin (Heads or Tails)"),
        SlashCommandSpec("/roll", "/roll [sides]", "Rolls a die (default 20 sides)"),
        SlashCommandSpec("/poll", "/poll Question | Opt1 | Opt2", "Creates a live interactive poll"),
        SlashCommandSpec("/help", "/help", "Shows available Concord slash commands"),
    )

    sealed class Outcome {
        data class PlainText(val text: String) : Outcome()
        data class Poll(val question: String, val options: List<String>) : Outcome()
        data class LocalHint(val text: String) : Outcome()
    }

    fun process(input: String): Outcome {
        val trimmed = input.trim()
        if (!trimmed.startsWith("/")) return Outcome.PlainText(trimmed)
        val cmd = trimmed.substringBefore(" ").lowercase()
        val args = trimmed.substringAfter(" ", "").trim()

        return when (cmd) {
            "/shrug" -> Outcome.PlainText(if (args.isBlank()) "¯\\_(ツ)_/¯" else "$args ¯\\_(ツ)_/¯")
            "/tableflip" -> Outcome.PlainText(if (args.isBlank()) "(╯°□°）╯︵ ┻━┻" else "$args (╯°□°）╯︵ ┻━┻")
            "/unflip" -> Outcome.PlainText(if (args.isBlank()) "┬─┬ノ( º _ ºノ)" else "$args ┬─┬ノ( º _ ºノ)")
            "/lenny" -> Outcome.PlainText(if (args.isBlank()) "( ͡° ͜ʖ ͡°)" else "$args ( ͡° ͜ʖ ͡°)")
            "/me" -> Outcome.PlainText(if (args.isBlank()) "*waves*" else "*$args*")
            "/spoiler" -> Outcome.PlainText(if (args.isBlank()) "||secret||" else "||$args||")
            "/coinflip" -> Outcome.PlainText("🪙 Coin flip result: **${if (Random.nextBoolean()) "Heads" else "Tails"}**")
            "/roll" -> {
                val sides = args.toIntOrNull()?.coerceIn(2, 1000) ?: 20
                val roll = Random.nextInt(1, sides + 1)
                Outcome.PlainText("🎲 Rolled a **d$sides**: **$roll**")
            }
            "/poll" -> {
                val parts = args.split("|").map { it.trim() }.filter { it.isNotBlank() }
                if (parts.size < 3) {
                    Outcome.LocalHint("Usage: /poll Question | Option 1 | Option 2")
                } else {
                    Outcome.Poll(parts.first().take(200), parts.drop(1).take(6).map { it.take(80) })
                }
            }
            "/help" -> Outcome.LocalHint(
                commands.joinToString("\n") { "**${it.usage}** — ${it.description}" }
            )
            else -> Outcome.PlainText(trimmed)
        }
    }
}
