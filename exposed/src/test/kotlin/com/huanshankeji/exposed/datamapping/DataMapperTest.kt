package com.huanshankeji.exposed.datamapping

import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.core.statements.UpdateBuilder
import org.jetbrains.exposed.v1.core.statements.UpdateStatement
import kotlin.test.Test
import kotlin.test.assertEquals

class DataMapperTest {
    @Test
    fun testReadAndWriteWithCustomMapper() {
        val table = Table("items")
        val quantity = table.integer("quantity")
        val mapper = object : DataMapper<Int> {
            override val neededColumns = listOf(quantity)

            override fun resultRowToData(resultRow: ResultRow) = resultRow[quantity]

            override fun setUpdateBuilder(data: Int, updateBuilder: UpdateBuilder<*>) {
                updateBuilder[quantity] = data
            }
        }

        val row = ResultRow.createAndFillValues(mapOf(mapper.neededColumns.single() to 42))
        val statement = UpdateStatement(table, limit = null)
        val setter: Table.(UpdateBuilder<*>) -> Unit = mapper.updateBuilderSetter(mapper.resultRowToData(row))
        table.setter(statement)
        assertEquals(quantity to 42, statement.firstDataSet.single())
    }
}
