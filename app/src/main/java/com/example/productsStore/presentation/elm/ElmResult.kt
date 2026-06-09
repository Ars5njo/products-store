package com.example.productsstore.presentation.elm

data class ElmResult<State, Effect>(
    val state: State,
    val effects: List<Effect> = emptyList(),
)
