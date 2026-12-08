package org.valhest.lib.extensions

import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent

fun String.text(): MutableComponent = Component.literal(this)

fun String.translated(vararg args: Any): MutableComponent = Component.translatable(this, *args)

fun MutableComponent.color(color: ChatFormatting): MutableComponent = withStyle(color)

fun MutableComponent.color(rgb: Int): MutableComponent = withColor(rgb)

fun MutableComponent.bold(): MutableComponent = withStyle(ChatFormatting.BOLD)

fun MutableComponent.italic(): MutableComponent = withStyle(ChatFormatting.ITALIC)

fun MutableComponent.underlined(): MutableComponent = withStyle(ChatFormatting.UNDERLINE)

operator fun Component.plus(other: Component): MutableComponent = copy().append(other)

operator fun Component.plus(other: String): MutableComponent = copy().append(other)

