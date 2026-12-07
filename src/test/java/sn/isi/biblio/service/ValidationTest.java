package sn.isi.biblio.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import sn.isi.biblio.exception.BusinessRuleException;

class ValidationTest {

    @Test
    void requireTextTrimsAndRejectsBlank() {
        assertEquals("Roman", Validation.requireText("  Roman ", "Le libellé", 100));
        assertThrows(BusinessRuleException.class, () -> Validation.requireText("   ", "Le libellé", 100));
        assertThrows(BusinessRuleException.class, () -> Validation.requireText(null, "Le libellé", 100));
        assertThrows(BusinessRuleException.class, () -> Validation.requireText("x".repeat(101), "Le libellé", 100));
    }

    @Test
    void optionalTextReturnsNullWhenBlank() {
        assertNull(Validation.optionalText("  ", "Éditeur", 150));
    }

    @Test
    void isbnAcceptsTenOrThirteenDigitsWithOrWithoutHyphens() {
        assertEquals("978-2-1000-0001-0", Validation.requireIsbn("978-2-1000-0001-0"));
        assertEquals("9782100000010", Validation.requireIsbn("9782100000010"));
        assertEquals("200000001X", Validation.requireIsbn("200000001X"));
        assertThrows(BusinessRuleException.class, () -> Validation.requireIsbn("12345"));
        assertThrows(BusinessRuleException.class, () -> Validation.requireIsbn("abcdefghijklm"));
    }

    @Test
    void emailMustLookLikeAnEmail() {
        assertEquals("awa.ndiaye@etu.example.sn", Validation.requireEmail("awa.ndiaye@etu.example.sn"));
        assertThrows(BusinessRuleException.class, () -> Validation.requireEmail("awa.ndiaye"));
        assertThrows(BusinessRuleException.class, () -> Validation.requireEmail("a@b"));
    }

    @Test
    void levelMustBeL1ToM2() {
        assertEquals("L3", Validation.requireLevel("l3"));
        assertEquals("M2", Validation.requireLevel("M2"));
        assertThrows(BusinessRuleException.class, () -> Validation.requireLevel("L4"));
        assertThrows(BusinessRuleException.class, () -> Validation.requireLevel("D1"));
    }
}
