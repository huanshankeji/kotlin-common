package com.huanshankeji.exposed.v1.core

import org.jetbrains.exposed.v1.core.Case
import org.jetbrains.exposed.v1.core.Op
import org.jetbrains.exposed.v1.core.booleanLiteral
import org.jetbrains.exposed.v1.core.eq

/** Requires [consequence] only when the condition is true. A SQL NULL condition passes. */
infix fun Op<Boolean>.implies(consequence: Op<Boolean>): Op<Boolean> =
    Case().When(this, consequence).Else(booleanLiteral(true)) eq booleanLiteral(true)
