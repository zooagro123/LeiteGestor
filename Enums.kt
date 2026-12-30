package com.leitegestor.data.database.entities

enum class Sex {
    FEMALE, MALE
}

enum class Origin {
    OWN_BORN,       // Nascida na propriedade
    PURCHASED,      // Comprada
    DONATION,       // Doação
    LEASE           // Arrendada/Parceria
}

enum class AnimalCategory {
    CALF,                   // Bezerra (0-12 meses)
    HEIFER,                 // Novilha (12-24 meses, não prenhe)
    PREGNANT_HEIFER,        // Novilha prenhe
    LACTATING_COW,          // Vaca em lactação
    DRY_COW,                // Vaca seca
    PREGNANT_COW,           // Vaca prenhe (não em lactação)
    BULL,                   // Touro
    OTHER                   // Outro
}

enum class AnimalStatus {
    ACTIVE,         // Ativo no rebanho
    SOLD,           // Vendido
    DECEASED,       // Falecido
    CULLED,         // Descartado
    TRANSFERRED,    // Transferido para outra propriedade
    ARCHIVED        // Arquivado (histórico)
}

enum class Breed {
    GIROLANDO,
    HOLANDES,
    JERSEY,
    GUERNSEY,
    PARDO_SUIÇO,
    OUTROS,
    CRUZAMENTO
}

enum class FeedCategory {
    ROUGHAGE,           // Volumosos
    CONCENTRATE,        // Concentrados
    SILAGE,             // Silagens
    HAY,                // Feno
    PASTURE,            // Pastagens
    MINERAL_SUPPLEMENT, // Suplementos minerais
    NUCLEUS,            // Núcleos
    OTHER               // Outros
}

enum class FeedUnit {
    KG,     // Quilograma
    TON     // Tonelada
}

enum class TransactionType {
    REVENUE,    // Receita
    EXPENSE,    // Despesa
    INVESTMENT  // Investimento
}

enum class TransactionUnit {
    LITER,      // Litro
    KG,         // Quilograma
    HEAD,       // Cabeça
    HECTARE,    // Hectare
    UNIT,       // Unidade
    MONTH,      // Mês
    SERVICE     // Serviço
}

enum class PaymentMethod {
    CASH,           // Dinheiro
    PIX,            // PIX
    TRANSFER,       // Transferência
    CHECK,          // Cheque
    CARD,           // Cartão
    INSTALLMENT,    // Parcelado
    OTHER           // Outro
}

enum class TransactionStatus {
    SETTLED,    // Pago/Recebido
    PENDING     // A pagar/A receber
}

enum class EconomicClassification {
    COE,                    // Custo Operacional Efetivo (desembolso)
    DEPRECIATION,           // Depreciação (para COT)
    FAMILY_LABOR,           // Mão de obra familiar (para COT)
    OPPORTUNITY_CAPITAL,    // Custo oportunidade capital (para CT)
    OPPORTUNITY_LAND,       // Custo oportunidade terra (para CT)
    REVENUE,                // Receitas
    NONE                    // Investimentos, etc.
}

enum class ReproductionEventType {
    ESTRUS_OBSERVED,        // Cio observado
    ARTIFICIAL_INSEMINATION, // Inseminação artificial
    FIXED_TIME_AI,           // IATF
    NATURAL_MATING,          // Cobertura natural
    PREGNANCY_DIAGNOSIS,     // Diagnóstico de gestação
    DRY_OFF,                 // Secagem
    CALVING,                 // Parto
    ABORTION,                // Aborto
    PREGNANCY_LOSS           // Perda gestacional
}

enum class PregnancyResult {
    POSITIVE,
    NEGATIVE,
    RECHECK
}

enum class HealthEventType {
    VACCINATION,            // Vacinação
    DEWORMING,              // Vermifugação
    ECTOPARASITE_CONTROL,   // Controle de ectoparasitas
    TREATMENT,              // Tratamento
    MASTITIS,               // Mastite
    HOOF_TRIMMING,          // Casqueamento
    EXAMINATION,            // Exames
    VETERINARY_PROCEDURE,   // Procedimento veterinário
    OTHER                   // Outras ocorrências
}

enum class WeightMethod {
    SCALE,              // Balança
    TAPE_ESTIMATE,      // Fita métrica (estimativa)
    VISUAL_ESTIMATE     // Estimativa visual
}

enum class InvestmentCategory {
    ANIMALS,            // Animais
    MACHINERY,          // Máquinas
    EQUIPMENT,          // Equipamentos
    CONSTRUCTION,       // Construções
    IMPROVEMENTS,       // Benfeitorias
    PASTURE_FORMATION,  // Formação de pastagens
    INFRASTRUCTURE,     // Instalações
    OTHER               // Outros
}

enum class DepreciationMethod {
    STRAIGHT_LINE,          // Linear
    DECLINING_BALANCE,      // Saldo decrescente
    UNITS_OF_PRODUCTION     // Unidades produzidas
}