package mn.edu.must.sqat;

// ЛАБ 11-ийн ЭХЛЭЛИЙН тестийн багц.
// АНХААР: Энэ багц JaCoCo-гоор Line 100% (Branch 38/41) өгдөг —
// гэхдээ assertion-ууд нь ЗОРИУДААР СУЛ бичигдсэн.
// Таны даалгавар: PIT-ээр амьд үлдсэн мутантуудыг олж,
// тестүүдийг ХҮЧТЭЙ болгож mutation score-ийг өсгөх.

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScholarshipCalculatorTest {

    ScholarshipCalculator calc;

    @BeforeEach
    void setUp() { calc = new ScholarshipCalculator(); }

    // ---- letterGrade: яг үсгэн дүнг шалгана (B1: assertNotNull → assertEquals) ----

    @Test
    void letterGrade_exactValues() {
        assertEquals("A", calc.letterGrade(95));
        assertEquals("B", calc.letterGrade(85));
        assertEquals("C", calc.letterGrade(75));
        assertEquals("D", calc.letterGrade(65));
        assertEquals("F", calc.letterGrade(30));
    }

    @Test
    void letterGrade_invalidInputs_throw() {
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(-1));
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(101));
    }

    // ---- gpa: голчийн яг утгыг шалгана (B1: assertTrue(муж) → assertEquals) ----

    @Test
    void gpa_exactValues() {
        assertEquals(3.5, calc.gpa(new double[]{95, 85}), 1e-9); // A,B -> (4+3)/2
        assertEquals(1.5, calc.gpa(new double[]{75, 65}), 1e-9); // C,D -> (2+1)/2
        assertEquals(0.0, calc.gpa(new double[]{40}), 1e-9);     // F   -> 0
    }

    @Test
    void gpa_invalidInputs_throw() {
        assertThrows(IllegalArgumentException.class, () -> calc.gpa(null));
        assertThrows(IllegalArgumentException.class, () -> calc.gpa(new double[]{}));
    }

    // ---- scholarship: тэтгэлгийн яг дүнг шалгана (B1: assertTrue(муж) → assertEquals) ----

    @Test
    void scholarship_exactValues() {
        assertEquals(100, calc.scholarship(3.9, 16, false)); // gpa>=3.8 && credits>=15
        assertEquals(70,  calc.scholarship(3.5, 13, false)); // gpa>=3.4 && credits>=12
        assertEquals(50,  calc.scholarship(3.1, 5, false));  // gpa>=3.0
        assertEquals(0,   calc.scholarship(2.0, 1, false));  // бусад
        assertEquals(0,   calc.scholarship(4.0, 20, true));  // зөрчилтэй
    }

    @Test
    void scholarship_invalidInputs_throw() {
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(4.1, 10, false));
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(3.0, -1, false));
    }

    // ================= B2: зааг утгын тестүүд =================

    // letterGrade-ийн бүх заагийг яг шалгаж boundary мутантуудыг унагана
    @Test
    void letterGrade_boundaries() {
        assertEquals("A", calc.letterGrade(100));   // дээд хязгаар
        assertEquals("A", calc.letterGrade(90));    // 90 -> A
        assertEquals("B", calc.letterGrade(89.99)); // 89.99 -> B
        assertEquals("B", calc.letterGrade(80));    // 80 -> B
        assertEquals("C", calc.letterGrade(79.99)); // 79.99 -> C
        assertEquals("C", calc.letterGrade(70));    // 70 -> C
        assertEquals("D", calc.letterGrade(69.99)); // 69.99 -> D
        assertEquals("D", calc.letterGrade(60));    // 60 -> D
        assertEquals("F", calc.letterGrade(59.99)); // 59.99 -> F
        assertEquals("F", calc.letterGrade(0));     // доод хязгаар
    }

    // gpa switch-ийн бүх үсгэн дүнг яг голчоор шалгана (switch default мутант г.м.)
    @Test
    void gpa_eachLetterGrade() {
        assertEquals(4.0, calc.gpa(new double[]{95}), 1e-9); // A
        assertEquals(3.0, calc.gpa(new double[]{85}), 1e-9); // B
        assertEquals(2.0, calc.gpa(new double[]{75}), 1e-9); // C
        assertEquals(1.0, calc.gpa(new double[]{65}), 1e-9); // D
        assertEquals(0.0, calc.gpa(new double[]{30}), 1e-9); // F
    }

    // scholarship-ийн зааг ба оролтын хязгаар
    @Test
    void scholarship_boundaries() {
        assertEquals(100, calc.scholarship(3.8, 15, false)); // яг зааг -> 100
        assertEquals(70,  calc.scholarship(3.4, 12, false)); // яг зааг -> 70
        assertEquals(50,  calc.scholarship(3.0, 0, false));  // яг зааг -> 50
        assertEquals(0,   calc.scholarship(0.0, 0, false));  // gpa=0, credits=0 (доод хязгаар)
        assertEquals(50,  calc.scholarship(4.0, 0, false));  // gpa=4 (дээд хязгаар)
    }

    // нөхцөлийн removed-conditional мутантуудыг унагах хосолсон оролтууд
    @Test
    void scholarship_conditionCombos() {
        assertEquals(70, calc.scholarship(3.5, 15, false)); // gpa<3.8 ч credits>=15 -> 100 болохгүй
        assertEquals(50, calc.scholarship(3.9, 10, false)); // gpa>=3.8 ч credits<15 -> 100 болохгүй
        assertEquals(50, calc.scholarship(3.0, 12, false)); // gpa<3.4 -> 70 болохгүй
        assertEquals(50, calc.scholarship(3.5, 5, false));  // credits<12 -> 70 болохгүй
    }
}
