package org.agmas.noellesroles;

import dev.doctor4t.wathe.game.GameConstants;

public interface NoellesRolesConstants {
    // Role Ability Costs

    // Coroner
    int Coroner_BodyAbilityCost = 100;
    int Coroner_AbilityCooldown = GameConstants.getInTicks(0, 10);

    // Phantom
    int Phantom_InvisTimer = GameConstants.getInTicks(0, 20);
    int Phantom_InvisCooldown = GameConstants.getInTicks(1, 20);
    int Phantom_InvisCost = 50;
    // Swapper
    int Swapper_MinTimeTicks = 30;
    int Swapper_MaxTimeTicks = 50;
    int Swapper_SwapCost = 50;

    // Jester
    int Jester_KillActivity = 100;
    int Jester_MajorActivity = 3;
    int Jester_MinorActivity = 2;
    int Jester_LowestActivity = 1;
}
