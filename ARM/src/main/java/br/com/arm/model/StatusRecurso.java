package br.com.arm.model;

public enum StatusRecurso {
    DISPONIVEL,
    EM_USO,
    MANUTENCAO,
    FORA_DE_SERVICO,
    INATIVO;

    public static StatusRecurso fromDisplay(String value) {
        if (value == null || value.isBlank()) return DISPONIVEL;
        return switch (value.trim().toLowerCase()) {
            case "disponível", "disponivel" -> DISPONIVEL;
            case "em uso", "em_uso" -> EM_USO;
            case "em manutenção", "em manutencao", "manutencao" -> MANUTENCAO;
            case "fora de serviço", "fora de servico", "fora_de_servico" -> FORA_DE_SERVICO;
            case "inativo" -> INATIVO;
            default -> throw new IllegalArgumentException("Status de recurso inválido: " + value);
        };
    }

    public String toDisplay() {
        return switch (this) {
            case DISPONIVEL -> "Disponível";
            case EM_USO -> "Em uso";
            case MANUTENCAO -> "Em manutenção";
            case FORA_DE_SERVICO -> "Fora de serviço";
            case INATIVO -> "Inativo";
        };
    }
}
