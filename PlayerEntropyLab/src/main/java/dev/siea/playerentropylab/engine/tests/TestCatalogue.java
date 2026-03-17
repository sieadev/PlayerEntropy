package dev.siea.playerentropylab.engine.tests;

import dev.siea.playerentropylab.engine.tests.visual.BrownianCloudTest;
import dev.siea.playerentropylab.engine.tests.visual.BuffonNeedleTest;
import dev.siea.playerentropylab.engine.tests.visual.LevyFlightTest;
import dev.siea.playerentropylab.engine.tests.visual.MonteCarloPiTest;
import dev.siea.playerentropylab.engine.tests.visual.RandomWalkTest;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public final class TestCatalogue {
    private final Map<String, LabTest> byKey;

    public TestCatalogue() {
        this.byKey = Map.of(
                "montecarlo_pi", new MonteCarloPiTest(),
                "buffon", new BuffonNeedleTest(),
                "random_walk", new RandomWalkTest(),
                "levy_flight", new LevyFlightTest(),
                "brownian_cloud", new BrownianCloudTest()
        );
    }

    public Optional<LabTest> get(String key) {
        return Optional.ofNullable(byKey.get(key));
    }

    public Collection<LabTest> all() {
        return byKey.values().stream().collect(Collectors.toUnmodifiableList());
    }
}

