package com.example.workmate_assignment.presentation.navigation

import androidx.compose.runtime.mutableStateListOf

class Navigator(
    start: Destination
) {
    private val stack = mutableStateListOf(start)
    val current: Destination get() = stack.last()

    fun navigate(to: Destination) { stack.add(to) }
    fun pop() { if (stack.size > 1) stack.removeAt(stack.lastIndex) }
    fun popTo(to: Destination) {
        if (stack.contains(to)) {
            stack.removeRange(stack.indexOf(to) + 1, stack.size)
        } else {
            println("Warning: Failed to pop navGraph to $to. Value doesn't exist in the stack. " +
                    "Current stack: $stack")
        }
    }
}