package com.poderes.elementais;

public enum Element {
    FIRE("fire", "§6", new String[]{"Bola de Fogo", "Rastro de Fogo", "Anel de Fogo", "Investida Flamejante", "Inferno"}, new int[]{5, 8, 10, 8, 40}),
    WATER("water", "§b", new String[]{"Jato d'Água", "Onda Gigante", "Orvalho Curativo", "Redemoinho", "Mega Onda"}, new int[]{5, 9, 14, 12, 40}),
    EARTH("earth", "§2", new String[]{"Cratera", "Vala", "Pedregulho", "Terremoto", "Abismo"}, new int[]{6, 8, 7, 14, 40}),
    AIR("air", "§f", new String[]{"Rajada", "Salto de Vento", "Tornado", "Lâmina de Ar", "Furacão"}, new int[]{4, 6, 12, 6, 40}),
    LIGHTNING("lightning", "§e", new String[]{"Golpe de Trovão", "Raio em Cadeia", "Investida Relâmpago", "Tempestade", "Trovão Supremo"}, new int[]{6, 8, 8, 16, 45});

    public final String id, color;
    public final String[] names;
    public final int[] cooldownSeconds;

    Element(String id, String color, String[] names, int[] cd) {
        this.id = id; this.color = color; this.names = names; this.cooldownSeconds = cd;
    }
}
