package com.luchomart.traductores;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

class GlossaryTest {
    private static final Map<String, String> EN = Map.of("block.minecraft.iron_ore", "Iron Ore");

    @Test
    void oreSigueLaPalabraOficialDeLaVariante() {
        Glossary ar = new Glossary();
        ar.addVanilla(EN, Map.of("block.minecraft.iron_ore", "Mineral de hierro"));
        assertEquals("Mineral", ar.relevant(List.of("Lead Ore"), "mod").get("Ore"));

        Glossary es = new Glossary();
        es.addVanilla(EN, Map.of("block.minecraft.iron_ore", "Mena de hierro"));
        assertEquals("Mena", es.relevant(List.of("Lead Ore"), "mod").get("Ore"));
    }

    @Test
    void oreSoloComoPalabraEntera() {
        Glossary g = new Glossary();
        g.addVanilla(EN, Map.of("block.minecraft.iron_ore", "Mineral de hierro"));
        assertFalse(g.relevant(List.of("More ores? Explore!"), "mod").containsKey("Ore"));
    }

    @Test
    void sinTraduccionOficialNoAgregaNada() {
        assertNull(Glossary.oreWord("Iron Ore", null));
        assertNull(Glossary.oreWord("Iron Ore", "Iron Ore"));
        assertNull(Glossary.oreWord(null, "Mineral de hierro"));
    }
}
