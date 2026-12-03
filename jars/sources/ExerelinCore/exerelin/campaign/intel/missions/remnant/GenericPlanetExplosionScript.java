package exerelin.campaign.intel.missions.remnant;

import com.fs.starfarer.api.campaign.PlanetAPI;
import com.fs.starfarer.api.impl.campaign.PlanetExplosionScript;

public class GenericPlanetExplosionScript extends PlanetExplosionScript {

	protected String descIdAfter;

	public GenericPlanetExplosionScript(PlanetAPI planet, String descIdAfter) {
		super(planet);
		this.descIdAfter = descIdAfter;
	}

	@Override
	public void advance(float amount) {
		super.advance(amount);
		if ("planet_sindria_exploded".equals(planet.getCustomDescriptionId())) {
			planet.setCustomDescriptionId(descIdAfter);
		}
	}
}
