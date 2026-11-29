# Fråg GENESIS — Development roadmap
Revision 2026-11-29. Versions are milestones, not delivery dates. Existing saves must not be reset. Preserve lineage, RNG, simulation clock, configuration and audit history. v0.3.2 climate code is published; later milestones below are planned, not implemented.

| Milestone | Scope | Acceptance gate |
|---|---|---|
| 0.3.2 Climate | Annual period, seasonal temperature, photoperiod, oxygen, nutrient renewal and currents | Periodic continuity, bounds, saved phase; UI and Pixel test |
| 0.4 Genome and morphogenesis | Per-individual genotype/phenotype map, mutation audit (before/after, generation, locus), developmental graph, cell differentiation, body symmetry, appendage modules, constrained joints and locomotion | Zero limbs at founding; mutation can add/remove modules, expression depends on resources; offspring inherits genome; manual phenotype changes distinguished from inherited variants; tests compare fitness under multiple seeds |
| 0.5 Chemistry | Unit-aware species catalog, finite matter stocks, reaction stoichiometry, carbonate buffering, gas exchange, nitrogen cycle, nutrient assimilation, osmosis, diffusion/advection | Element and charge balance for closed reactions, nonnegative concentrations, bounded energy accounting, calibrated reference cases, validated JSON |
| 0.6 Land | Terrain heightfield, shore/intertidal/soil/air, water level, rainfall and humidity, traction, gravity/buoyancy, respiration, desiccation, UV and thermal exposure | Same entity can cross shore; survival depends on gas exchange, water loss and support; no forced evolution toward legs |
| 0.7 Ecology | Producers, consumers, decomposers, finite resource cycles, food web, habitats, parasites and symbiosis | Mass and energy budget incl. explicit external fluxes; population and extinction audit, multi-seed trials |
| 0.8 Neural life | Receptor-specific signals, sensor history, evolved neural topology, associative learning, communication, action monitoring | Compare frozen vs plastic networks, novel stimuli, measurable discrimination, no invented subjective thoughts or guaranteed language |
| 0.9 Planetary laboratory | Configurable atmosphere, gravity, axial tilt, orbital period, climate extremes, multiple biomes and hypothetical chemistry | Explicit real vs speculative model tags; units and boundary conditions validated; repeatable seeded experiments |
| 1.0 Universe | Rust simulation ownership, Android renderer, creator packs (GLB + validated JSON), disk snapshots, timelines, experiments, export | Migration tests, real-device background and thermal tests, reproducible benchmarks, no silent save loss |

## Aquatic reference preset (illustrative, not universal organism safety limits)
Freshwater lake: 20 C reference, pH 7.2, dissolved O2 8 mg/L (check saturation from T, salinity and atmospheric pressure), salinity 0.2 g/L, TAN 0.05 mg N/L, nitrite 0.01 mg N/L, nitrate 2 mg N/L, alkalinity 60 mg/L as CaCO3, hardness 80 mg/L as CaCO3. Concentrations are initial example inputs; toxicity species-specific. TAN = NH3-N + NH4-N; distinguish mg N/L from mg compound/L. Compute NH3 fraction from temperature and pH, nitrification consuming oxygen and alkalinity, carbonate speciation from alkalinity/DIC, gas exchange and external fluxes. Mass conservation and realistic chemistry precede claims of biological accuracy.
Reference terrestrial atmosphere: dry air approximately 78.08% N2, 20.95% O2, 0.93% Ar, CO2 user-defined ~0.04%; pressure 101.325 kPa, gravity 9.81 m/s2. Humidity variable; soil water content, pH, nutrient ions, texture and permeability configurable. Partial pressures must account for water vapor. Temperature, precipitation, wind and UV configurable; no universal tolerable range.
Planet/season: annual period 365 days by default, configurable, daily cycle separate, climate response lag configurable. Temperature limits are seasonal means unless daily amplitude included. Phase changes must not reset world age. Seasonal oxygen approximation currently not a full gas-exchange model.

## Architecture
Rust currently provides neural activation/plasticity and metabolic kernels through JNI, not the whole engine. Move state, ecology, chemistry and morphogenesis into Rust incrementally with batched JNI snapshots and versioned persistence. GPU 3D display is separate from sensor simulation. Use adaptive substeps, CPU budget, effective speed telemetry. Android foreground service is best-effort, not guaranteed after force stop; no silent catch-up or reset. Keep proprietary and executable scripts out of creature packs.
## Validation and scientific sources
USGS dissolved oxygen and water: https://www.usgs.gov/water-science-school/science/dissolved-oxygen-and-water
EPA ammonia criteria: https://www.epa.gov/wqc/aquatic-life-criteria-ammonia
EPA aquatic criteria: https://www.epa.gov/wqc/national-recommended-water-quality-criteria-aquatic-life-criteria-table
NASA life detection and CHNOPS: https://astrobiology.nasa.gov/research/life-detection/about/
OpenStax Amphibians: https://openstax.org/books/biology-2e/pages/29-3-amphibians
Carbon/water reference mode is based on known biology; silicon or alternative solvents are speculative, not validated life chemistry. No guarantee of spontaneous intelligence, limbs, consciousness or human-like evolution. Real biochemical equations can be validated independently; invented organism parameters remain experimental.

## v0.3.3 Mars preset (implemented early)
Mars constants: 3.711 m/s², 669.6 sols/year, sol 24h39m35.244s, axial tilt 25.2° (metadata), relative solar flux ~0.43. Terraforming assumptions: 80 kPa, dry air 21% O2, 0.1% CO2, 0.9% Ar, remaining 78% N2, seasonal water means 8–22 °C. Approximate equilibrium dissolved oxygen polynomial with vapor pressure, oxygen partial pressure and empirical salinity correction; not a dynamic gas exchange or validated climate model. No land or global terrain yet. See NASA https://science.nasa.gov/mars/facts/ and https://www.giss.nasa.gov/tools/mars24/help/notes.html and https://www.nasa.gov/news-release/mars-terraforming-not-possible-using-present-day-technology/ .
