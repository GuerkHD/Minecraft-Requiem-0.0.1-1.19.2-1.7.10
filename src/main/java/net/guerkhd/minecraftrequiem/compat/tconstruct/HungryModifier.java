package net.guerkhd.minecraftrequiem.compat.tconstruct;

import net.guerkhd.minecraftrequiem.event.ModEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.Tags;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.mining.BlockBreakModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.context.ToolHarvestContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

//SNIPPET:34
public class HungryModifier extends Modifier implements MeleeHitModifierHook, BlockBreakModifierHook
{
    @Override
    protected void registerHooks(Builder hookBuilder)
    {
        hookBuilder.addHook(this, ModifierHooks.MELEE_HIT, ModifierHooks.BLOCK_BREAK);
    }

    /** Jedes Guerk-Teil ist eine Stufe, jede Stufe 1/3 Chance: ab Stufe 3 klappt es immer. */
    private static boolean roll(ModifierEntry modifier, RandomSource random)
    {
        return random.nextInt(3) < modifier.getLevel();
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageDealt)
    {
        LivingEntity target = context.getLivingTarget();
        LivingEntity attacker = context.getAttacker();
        if(target != null && roll(modifier, attacker.getRandom())) ModEvents.foodLeech(attacker, target, 1);
    }

    @Override
    public void afterBlockBreak(IToolStackView tool, ModifierEntry modifier, ToolHarvestContext context)
    {
        ServerPlayer player = context.getPlayer();
        if(player != null && context.getState().is(Tags.Blocks.ORES) && roll(modifier, player.getRandom()))
        {
            player.getFoodData().setFoodLevel(Math.min(20, player.getFoodData().getFoodLevel() + 1));
        }
    }
}
