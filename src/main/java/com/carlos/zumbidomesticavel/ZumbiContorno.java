package com.carlos.zumbidomesticavel;

import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

/**
 * Contorno (efeito Brilho) do zumbi domesticado, visível através das paredes.
 * A cor do Brilho vem do time do scoreboard, então cada modo tem seu time:
 * Neutro = amarelo, Hostil = vermelho, Pacífico = verde.
 */
public final class ZumbiContorno {
    private ZumbiContorno() {}

    private static String nomeDoTime(ZumbiDados.Modo modo) {
        return switch (modo) {
            case NEUTRO -> "zd_neutro";
            case HOSTIL -> "zd_hostil";
            case PACIFICO -> "zd_pacifico";
        };
    }

    private static ChatFormatting cor(ZumbiDados.Modo modo) {
        return switch (modo) {
            case NEUTRO -> ChatFormatting.YELLOW;
            case HOSTIL -> ChatFormatting.RED;
            case PACIFICO -> ChatFormatting.GREEN;
        };
    }

    public static void aplicar(Zombie zumbi) {
        if (!(zumbi.level() instanceof ServerLevel nivel)) return;
        ZumbiDados.Modo modo = ZumbiDados.modo(zumbi);
        Scoreboard placar = nivel.getScoreboard();

        String nome = nomeDoTime(modo);
        PlayerTeam time = placar.getPlayerTeam(nome);
        if (time == null) {
            time = placar.addPlayerTeam(nome);
        }
        time.setColor(cor(modo));

        // Entrar no time novo já tira o zumbi do time antigo
        placar.addPlayerToTeam(zumbi.getScoreboardName(), time);
        zumbi.setGlowingTag(true);
    }

    public static void remover(Zombie zumbi) {
        if (!(zumbi.level() instanceof ServerLevel nivel)) return;
        nivel.getScoreboard().removePlayerFromTeam(zumbi.getScoreboardName());
    }
}
