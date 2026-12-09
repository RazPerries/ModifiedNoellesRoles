package org.agmas.noellesroles;

import dev.doctor4t.wathe.game.GameConstants;

public interface NoellesRolesConstants {
    // Role Ability Costs

    // Coroner
    int Coroner_BodyAbilityCost = 100;
    int Coroner_AbilityCooldown = GameConstants.getInTicks(0, 10);
    // Voodoo
    int Voodoo_AbilityCost = 150;
    int Voodoo_AbilityRefund = 100;
    int Voodoo_AbilityBlockRange = 50;
    int Voodoo_AbilityGlow = GameConstants.getInTicks(0, 30);

    int Voodoo_Alt_AbilityCost = 250;
    int Voodoo_Alt_AbilityRefund = 150;
    int Voodoo_Alt_AbilityBlockRange = 30;
    int Voodoo_Alt_AbilityGlow = GameConstants.getInTicks(0, 20);

    int Voodoo_FailCooldown = GameConstants.getInTicks(0, 20);
    int Voodoo_ChosenCooldown = GameConstants.getInTicks(0, 5);
    int Voodoo_AbilityUsedCooldown = GameConstants.getInTicks(0, 60);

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
