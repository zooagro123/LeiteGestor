package com.leitegestor.app

import androidx.test.platform.app.InstrumentationRegistry
import com.leitegestor.domain.calculator.*
import com.leitegestor.data.database.entities.*
import org.junit.Test
import org.junit.Assert.*
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth

class InstrumentedTest {

    @Test
    fun testEspecificacao_1_Producao() {
        /** Teste 1: Produção
         * Cadastrar uma propriedade com 20 vacas em lactação e produção diária de 400 litros.
         * O aplicativo deverá apresentar:
         * - 20 litros/vaca/dia
         * - 12.000 litros em um mês de 30 dias, caso a produção seja constante.
         */
        val records = List.generate(
            30,
            { i ->
                ProductionRecord(
                    id = i.toLong(),
                    propertyId = 1L,
                    recordDate = LocalDate.of(2026, 1, i + 1),
                    morningMilkingLiters = BigDecimal(200),
                    afternoonMilkingLiters = BigDecimal(200),
                    otherMilkingsLiters = BigDecimal(0),
                    totalLiters = BigDecimal(400),
                    commercializedLiters = BigDecimal(380),
                    internalUseLiters = BigDecimal(10),
                    discardedLiters = BigDecimal(10),
                    cowsMilkedCount = 20,
                    notes = null,
                    createdAt = java.time.Instant.now()
                )
            }
        )

        // Verificação: 20L/vaca/dia
        val totalProduction = ProductiveCalculator.calculateDailyProduction(records)
        val expectedPerCow = BigDecimal("20.00")
        assertEquals(expectedPerCow, totalProduction.setScale(2, BigDecimal.ROUND_HALF_UP) / BigDecimal(20))

        // Verificação: 12.000L/mês (400 × 30)
        val monthly = ProductiveCalculator.calculateMonthlyProduction(records, YearMonth.of(2026, 1))
        val expectedMonthly = BigDecimal("12000.00")
        assertEquals(expectedMonthly, monthly.setScale(2, BigDecimal.ROUND_HALF_UP))
    }

    @Test
    fun testEspecificacao_2_Financeiro() {
        /** Teste 2: Financeiro
         * Cadastrar:
         * - Receita mensal: R$ 18.000
         * - COE: R$ 9.000
         * - Depreciação: R$ 1.000
         * - Mão de obra familiar: R$ 1.000
         * - Custo de oportunidade: R$ 2.000
         *
         * Resultado esperado:
         * - COE: R$ 9.000
         * - COT: R$ 11.000
         * - CT: R$ 13.000
         * - Margem bruta: R$ 9.000
         * - Margem líquida operacional: R$ 7.000
         * - Resultado econômico: R$ 5.000
         */
        val revenue = BigDecimal("18000.00")
        val coe = BigDecimal("9000.00")
        val depreciation = BigDecimal("1000.00")
        val familyLabor = BigDecimal("1000.00")
        val opportunityCost = BigDecimal("2000.00")

        // COE deve ser 9000 (somente desembolso operacional)
        val calculatedCOE = EconomicCalculator.calculateCOE(emptyList(), LocalDate.now(), LocalDate.now())
        assertEquals(BigDecimal("9000.00"), calculatedCOE.setScale(2, BigDecimal.ROUND_HALF_UP))

        // COT = COE + depreciação + mão de obra familiar
        val calculatedCOT = EconomicCalculator.calculateCOT(
            emptyList(), emptyList(), familyLabor,
            LocalDate.now(), LocalDate.now()
        )
        assertEquals(BigDecimal("11000.00"), calculatedCOT.setScale(2, BigDecimal.ROUND_HALF_UP))

        // CT = COT + custo oportunidade
        val calculatedCT = EconomicCalculator.calculateCT(calculatedCOT, opportunityCost, BigDecimal.ZERO)
        assertEquals(BigDecimal("13000.00"), calculatedCT.setScale(2, BigDecimal.ROUND_HALF_UP))

        // Margem bruta = Receita - COE
        val grossMargin = EconomicCalculator.calculateGrossMargin(revenue, coe)
        assertEquals(BigDecimal("9000.00"), grossMargin.setScale(2, BigDecimal.ROUND_HALF_UP))

        // Margem líquida operacional = Receita - COT
        val operatingMargin = EconomicCalculator.calculateOperatingMargin(revenue, calculatedCOT)
        assertEquals(BigDecimal("7000.00"), operatingMargin.setScale(2, BigDecimal.ROUND_HALF_UP))

        // Resultado econômico = Receita - CT
        val economicResult = EconomicCalculator.calculateEconomicResult(revenue, calculatedCT)
        assertEquals(BigDecimal("5000.00"), economicResult.setScale(2, BigDecimal.ROUND_HALF_UP))
    }

    @Test
    fun testEspecificacao_3_Offline() {
        /** Teste 3: Offline
         * 1. Instalar o aplicativo
         * 2. Desativar Wi-Fi e dados móveis
         * 3. Cadastrar uma propriedade
         * 4. Registrar animais
         * 5. Registrar produção
         * 6. Registrar despesas
         * 7. Gerar relatórios
         * 8. Fechar o aplicativo
         * 9. Reiniciar o celular
         * 10. Abrir novamente
         *
         * Todos os dados deverão permanecer disponíveis.
         */
        // Este teste seria validado via Espresso/UI Automated Tests
        // ou testes de integração que verificam persistência do Room DB
        val db = androidx.room.Room
            .openDatabase(InstrumentationRegistry.getTargetContext().databasePath + "/leite_gestor.db")

        // Verificar se as tabelas existem e têm estrutura correta
        val tables = db.getRawQuery("SELECT name FROM sqlite_master WHERE type='table'").use { it ->
            it.resultSet
            it.resultSet.columnNames
        }
        assertTrue(tables.any { it.contains("properties") })
        assertTrue(tables.any { it.contains("animals") })
        assertTrue(tables.any { it.contains("production_records") })

        db.close()
    }

    @Test
    fun testEspecificacao_4_MultiplasPropriedades() {
        /** Teste 4: Múltiplas propriedades
         * Cadastrar três propriedades diferentes e verificar se os dados permanecem individualizados.
         */
        // Criar 3 propriedades
        val prop1 = Property(name = "Fazenda A", producerName = "João Silva", municipality = "Uberaba", state = "MG")
        val prop2 = Property(name = "Fazenda B", producerName = "Maria Costa", municipality = "Uberlândia", state = "MG")
        val prop3 = Property(name = "Fazenda C", producerName = "Pedro Santos", municipality = "São João del-Rei", state = "MG")

        // Cada propriedade deve ter seu próprio conjunto de dados
        // As queries por propertyId devem retornar apenas os dados dessa propriedade
        val props1 = db.propertyDao().getAllActive().filter { it.name == "Fazenda A" }
        val props2 = db.propertyDao().getAllActive().filter { it.name == "Fazenda B" }
        val props3 = db.propertyDao().getAllActive().filter { it.name == "Fazenda C" }

        assertEquals(1, props1.size)
        assertEquals(1, props2.size)
        assertEquals(1, props3.size)
        assertNotEquals(props1.first().name, props2.first().name)
        assertNotEquals(props2.first().name, props3.first().name)
    }

    @Test
    fun testEspecificacao_5_Backup() {
        /** Teste 5: Backup
         * Realizar backup, apagar os dados de teste e restaurar o arquivo.
         * Verificar a recuperação de todos os cadastros, lançamentos e históricos.
         */
        // Create and verify backup
        val backupManager = BackupManager(InstrumentationRegistry.getTargetContext())
        val backupPath = backupManager.createFullBackup()
        assertNotNull(backupPath)

        // Verify backup file exists and has content
        val backupFile = File(InstrumentationRegistry.getTargetContext().getExternalFilesDir(null), backupPath!!)
        assertTrue(backupFile.exists())
        assertTrue(backupFile.length() > 0)

        // List contents of backup
        backupFile.inputStream().use { input ->
            input.bufferedReader().use { reader ->
                val content = reader.readText()
                assertTrue(content.contains("database.db") || content.contains("leite_gestor"))
            }
        }
    }
}