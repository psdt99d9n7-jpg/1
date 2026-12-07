package island;

import lombok.Builder;
import lombok.Value;

// конфиг симуляции
// @Value делает класс неизменяемым: все поля private final, только геттеры, нет сеттеров
// equals/hashCode/toString генерируются сами
// @Builder позволяет удобно собирать: SimulationConfig.builder().islandWidth(100).build()
@Value
@Builder
public class SimulationConfig {

    @Builder.Default
    int islandWidth = 40;

    @Builder.Default
    int islandHeight = 15;

    @Builder.Default
    int tickDurationMs = 1000;

    @Builder.Default
    int maxTicks = 100;

    @Builder.Default
    int minAnimalsToContinue = 5;
}
