package br.com.arm.dto;

import java.util.List;

public final class ApiDtos {
    private ApiDtos() {}

    public record LoginRequest(String email, String password, String profile) {}
    public record UsuarioRequest(String name, String email, String password, String profile, String phone) {}
    public record UsuarioDto(Long id, String name, String email, String profile, boolean active, String phone) {}
    public record RecursoRequest(String name, String type, String model, String manufacturer, String pat, String status, String sensor) {}
    public record RecursoStatusRequest(String status) {}
    public record RecursoDto(Long id, String name, String type, String model, String manufacturer, String pat,
                             String status, String resp, String sensor) {}
    public record VinculoRequest(Long userId, Long resourceId, String observacao) {}
    public record VinculoDto(Long id, Long userId, String employeeName, String employeeEmail,
                             Long resourceId, String resourceName, String resourceType, String resourceModel,
                             String startedAt) {}
    public record OperacaoRequest(Long resourceId, String task, String field, String route, String mode) {}
    public record OperacaoDto(Long id, String code, String vehicle, String task, String field, String route, String mode, String status, int progress) {}
    public record HistoricoRequest(String item, String action) {}
    public record HistoricoDto(String date, String user, String item, String action) {}
    public record MessageDto(String message) {}

    public record TalhaoDto(Long id, String name, String crop, double area, int soil, int health,
                            String irrigation, String sensor, double ndvi) {}
    public record SensorDto(String id, String name, String robotId, String robot, String status,
                            double temperature, int humidity, int soil, double ph, int light,
                            double wind, double rain, int signal, String last, String area, String kind) {}
    public record WeatherDto(String updated, double temp, double feels, int humidity, double wind,
                             double rain, int pressure, int uv, int visibility) {}
    public record ForecastDto(String day, String icon, int min, int max, int rain, int wind) {}
    public record IrrigationDto(Long id, String field, String crop, int soil, int threshold,
                                String recommend, String duration, String reason, String status) {}
    public record AlertDto(Long id, String type, String title, String detail, String level, String time) {}
    public record AgriHistoryDto(String date, String field, String crop, String soil, String rain,
                                 String ndvi, String irrigation, String event) {}
    public record SmartFarmingDto(List<TalhaoDto> fields, List<SensorDto> sensors, WeatherDto weather,
                                  List<ForecastDto> forecast, List<IrrigationDto> irrigation,
                                  List<AlertDto> alerts, List<AgriHistoryDto> agriHistory) {}
}
