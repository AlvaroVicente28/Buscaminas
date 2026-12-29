package Clases;

import java.awt.Point;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
  
import Clases.Juego.Resultado;

public class JuegoTest {  
  private static final int SEED = 67;
  private static final int TAMANO = 5; // 5^2 = 25 casillas
  private static final int MINAS = 5;
  private static final Point PRIMER_CLICK = new Point(2, 2);
  private static final Point[] POSICION_MINAS = {new Point(0, 0), new Point(1, 0), new Point(4, 2), new Point(0, 3), new Point(0, 4)};
  
  private static Juego partida() {
    Juego juego = new Juego(TAMANO, MINAS, SEED);
    juego.clickDesp(PRIMER_CLICK.y, PRIMER_CLICK.x);
    return juego;
  }
  
  @Test 
  void testConstructor() {
    Juego juego = assertDoesNotThrow(() -> new Juego(TAMANO, MINAS, SEED));
    assertFalse(juego.haTerminado());
    assertTrue(juego.getPrimerClick());
  }

  @Test 
  void testConstructorInvalido() {
    assertThrows(IllegalArgumentException.class, () -> new Juego(TAMANO, 0, SEED));
    assertThrows(IllegalArgumentException.class, () -> new Juego(3, MINAS, SEED));
    assertThrows(IllegalArgumentException.class, () -> new Juego(TAMANO, 17, SEED)); // 17 + 9 > 5^2
  }

  @Test 
  void testPrimerClick() {
    Juego juego = new Juego(TAMANO, MINAS, SEED);
    assertTrue(juego.getPrimerClick());
    assertEquals(Resultado.HUECO, juego.clickDesp(PRIMER_CLICK.y, PRIMER_CLICK.x));
    assertTrue(juego.getCasilla(PRIMER_CLICK.y, PRIMER_CLICK.x).esVacia());
    assertFalse(juego.getPrimerClick());
    for (int i = -1; i <= 1; i++){
      for (int j = -1; j <= 1; j++){
        assertTrue(juego.getCasilla(PRIMER_CLICK.y + i, PRIMER_CLICK.x + j).esVisible());
        assertFalse(juego.getCasilla(PRIMER_CLICK.y + i, PRIMER_CLICK.x + j).hayMina());
      }
    }
  }

  @Test 
  void testPrimerClickList() {
    Juego juego = partida();
    Set<Point> esperado = new HashSet<>(List.of(new Point(1, 1), new Point(2, 1), new Point(3, 1), 
      new Point(1, 2), new Point(2, 2), new Point(3, 2), 
      new Point(1, 3), new Point(2, 3), new Point(3, 3), new Point(4, 3), 
      new Point(1, 4), new Point(2, 4), new Point(3, 4), new Point(4, 4)));
    assertEquals(esperado, new HashSet<>(juego.getList()));
    assertTrue(juego.getList().size() >= 9);
  }

  @Test 
  void testClickFueraDeLimites() {
    Juego juego = new Juego(TAMANO, MINAS, SEED);
    assertThrows(IndexOutOfBoundsException.class, () -> juego.clickDesp(6, 7));
  }

  @Test 
  void testPrimerClickBanderilla() {
    Juego juego = new Juego(TAMANO, MINAS, SEED);
    assertFalse(juego.clickBanderilla(PRIMER_CLICK.y, PRIMER_CLICK.x));
  }

  @Test 
  void testPrimerClickCentral() {
    Juego juego = new Juego(TAMANO, MINAS, SEED);
    assertEquals(Resultado.NADA, juego.clickCentral(PRIMER_CLICK.y, PRIMER_CLICK.x));
  }

  @Test 
  void testNumeros() {
    Juego juego = partida();
    assertEquals(0, juego.getCasilla(2, 2).getNum()); // Reveladas
    assertEquals(1, juego.getCasilla(2, 1).getNum());
    assertEquals(2, juego.getCasilla(1, 1).getNum());

    assertEquals(0, juego.getCasilla(0, 4).getNum()); // Ocultas
    assertEquals(1, juego.getCasilla(0, 2).getNum());
    assertEquals(2, juego.getCasilla(1, 0).getNum());
  }

  @Test 
  void testMinas() {
    Juego juego = partida();
    for (Point mina : POSICION_MINAS){
      assertTrue(juego.getCasilla(mina.y, mina.x).hayMina());
    }
  }

  @Test 
  void testContarMinas() { 
    Juego juego = partida();
    int contadorMinas = 0;
    for (int i = 0; i < TAMANO; i++){
      for (int j = 0; j < TAMANO; j++){
        if (juego.getCasilla(i, j).hayMina()){
          contadorMinas++;
        }
      }
    }
    assertEquals(MINAS, contadorMinas);
  }

  @Test 
  void testClickCasilla() { 
    Juego juego = partida();
    assertEquals(Resultado.NADA, juego.clickDesp(PRIMER_CLICK.y, PRIMER_CLICK.x));
    assertEquals(Resultado.SEGUIR, juego.clickDesp(0, 2));
    assertEquals(List.of(new Point(2, 0)), juego.getList());
    assertEquals(Resultado.NADA, juego.clickDesp(0, 2));
    assertEquals(new ArrayList<Point>(), juego.getList());
    assertEquals(1, juego.getCasilla(0, 2).getNum());
    assertEquals(Resultado.SEGUIR, juego.clickDesp(1, 0));
    assertEquals(2, juego.getCasilla(1, 0).getNum());
    assertEquals(List.of(new Point(0, 1)), juego.getList());
  }

  @Test 
  void testClickHueco() {
    Juego juego = partida();
    Set<Point> esperado = new HashSet<>(List.of(new Point(2, 0), new Point(3, 0), new Point(4, 0), new Point(4, 1)));
    assertEquals(Resultado.HUECO, juego.clickDesp(0, 4));
    assertEquals(esperado, new HashSet<Point>(juego.getList()));
    assertEquals(Resultado.NADA, juego.clickDesp(0, 4));
    assertEquals(Resultado.NADA, juego.clickDesp(0, 2));
  }

  @Test 
  void testPonerBanderilla() {
    Juego juego = partida();
    assertEquals(MINAS, juego.getBanderillasRestantes());

    assertFalse(juego.clickBanderilla(PRIMER_CLICK.y, PRIMER_CLICK.x));
    assertFalse(juego.getCasilla(PRIMER_CLICK.y, PRIMER_CLICK.x).esBanderilla());
    assertEquals(MINAS, juego.getBanderillasRestantes());

    assertTrue(juego.clickBanderilla(0, 0));
    assertTrue(juego.getCasilla(0, 0).esBanderilla());
    assertEquals(MINAS-1, juego.getBanderillasRestantes());

    assertTrue(juego.clickBanderilla(0, 0));
    assertFalse(juego.getCasilla(0, 0).esBanderilla());
    assertEquals(MINAS, juego.getBanderillasRestantes());
  }

  @Test 
  void testBanderillaFueraDeLimites() { //TODO

  }

  @Test 
  void testLimiteBanderillas() {
    Juego juego = partida();
    for (int i = 0; i < TAMANO; i++){
      juego.clickBanderilla(0, i);
    }
    assertFalse(juego.clickBanderilla(1, 0));
    assertTrue(juego.clickBanderilla(0, 0));
    assertTrue(juego.clickBanderilla(1, 0));
  }

  @Test 
  void testClickEnBanderilla() {
    Juego juego = partida();
    assertTrue(juego.clickBanderilla(0, 2));
    assertEquals(Resultado.NADA, juego.clickDesp(0, 2));
    assertTrue(juego.clickBanderilla(0, 2));
    assertEquals(Resultado.SEGUIR, juego.clickDesp(0, 2));
  }

  @Test 
  void testBanderillaEnHueco() {
    Juego juego = partida();
    juego.clickBanderilla(0, 3);
    assertEquals(MINAS-1, juego.getBanderillasRestantes());
    juego.clickDesp(0, 4);
    assertEquals(MINAS, juego.getBanderillasRestantes());
  }

  @Test 
  void testDerrota() { 
    Juego juego = partida();
    Set<Point> esperado = new HashSet<>(List.of(new Point(0, 0), new Point(1, 0), new Point(2, 0), new Point(3, 0), new Point(4, 0),
      new Point(0, 1), new Point(4, 1), new Point(0, 2), new Point(4, 2), new Point(0, 3), new Point(0, 4)));
    assertEquals(Resultado.DERROTA, juego.clickDesp(POSICION_MINAS[0].y, POSICION_MINAS[0].x));
    assertEquals(esperado, new HashSet<>(juego.getList()));
    assertTrue(juego.haTerminado());
    for (int i = 0; i < TAMANO; i++){
      for (int j = 0; j < TAMANO; j++){
        assertTrue(juego.getCasilla(i, j).esVisible());
        assertEquals(Resultado.NADA, juego.clickDesp(i, j));
        assertFalse(juego.clickBanderilla(i, j));
      }
    }
  }

  @Test 
  void testFallo() {
    Juego juego = partida();
    juego.clickBanderilla(0, 2);
    juego.clickBanderilla(0, 1);
    assertEquals(Resultado.DERROTA, juego.clickDesp(0, 0));
    assertTrue(juego.getCasilla(0, 2).esFallo());
    assertFalse(juego.getCasilla(0, 0).esFallo());
    assertFalse(juego.getCasilla(0, 1).esFallo());
    assertTrue(juego.getCasilla(0, 1).esBanderilla());
  }

  @Test 
  void testVictoria() {
    Juego juego = partida();
    Resultado resultado = null;
    for (Point mina : POSICION_MINAS){
      juego.clickBanderilla(mina.y, mina.x);
    }
    for (int i = 0; i < TAMANO && !juego.haTerminado(); i++){
      for (int j = 0; j < TAMANO && !juego.haTerminado(); j++){
        assertFalse(juego.haTerminado());
        resultado = juego.clickDesp(i, j);
      }
    }
    assertEquals(Resultado.VICTORIA, resultado);
    assertTrue(juego.haTerminado());
  }

  @Test 
  void testVictoriaHueco() { //TODO

  }

  @Test 
  void testClickCentral() {
    Juego juego = partida();
    assertEquals(Resultado.NADA, juego.clickCentral(PRIMER_CLICK.y, PRIMER_CLICK.x));
    assertEquals(Resultado.NADA, juego.clickCentral(3, 0));
    juego.clickBanderilla(3, 0);
    assertEquals(1, juego.getCasilla(2, 1).getNum());
    assertEquals(Resultado.HUECO, juego.clickCentral(2, 1));
    assertEquals(new HashSet<Point>(List.of(new Point(0, 1), new Point(0, 2))), new HashSet<Point>(juego.getList()));
    assertTrue(juego.getCasilla(3, 0).esBanderilla());
  }

  @Test 
  void testClickCentralFueraDeLimite() { //TODO

  }

  @Test 
  void testClickCentralHueco() {
    Juego juego = partida();
    juego.clickBanderilla(0, 1);
    assertEquals(1, juego.getCasilla(1, 2).getNum());
    assertEquals(Resultado.HUECO, juego.clickCentral(1, 2));
    assertEquals(new HashSet<Point>(List.of(new Point(2, 0), new Point(3, 0), new Point(4, 0), new Point(4, 1))), new HashSet<Point>(juego.getList()));
  }

  @Test 
  void testClickCentralMalNumBanderillas() {
    Juego juego = partida();
    assertEquals(2, juego.getCasilla(1, 1).getNum());

    juego.clickBanderilla(0, 0);
    assertEquals(Resultado.NADA, juego.clickCentral(1, 1));

    juego.clickBanderilla(0, 1);
    juego.clickBanderilla(1, 0);
    assertEquals(Resultado.NADA, juego.clickCentral(1, 1));
  }

  @Test 
  void testClickCentralDerrota() {
    Juego juego = partida();
    juego.clickBanderilla(0, 2);
    assertEquals(1, juego.getCasilla(1, 2).getNum());
    assertEquals(Resultado.DERROTA, juego.clickCentral(1, 2));
    assertTrue(juego.getCasilla(0, 2).esFallo());
    assertTrue(juego.haTerminado());
  }

  @Test 
  void testClickCentralVictoria() {
    Juego juego = partida();
    Resultado resultado = null;
    for (Point mina : POSICION_MINAS){
      juego.clickBanderilla(mina.y, mina.x);
    }
    for (int i = 0; i < TAMANO && !juego.haTerminado(); i++){
      for (int j = 0; j < TAMANO && !juego.haTerminado(); j++){
        assertFalse(juego.haTerminado());
        resultado = juego.clickCentral(i, j);
      }
    }
    assertEquals(Resultado.VICTORIA, resultado);
    assertTrue(juego.haTerminado());
  }

  @Test 
  void testToString() {
    final String TABLERO_PRIMER_CLICK =  
      "#\t#\t#\t#\t#\t\n" + 
      "#\t2\t1\t1\t#\t\n" + 
      "#\t1\t.\t1\t#\t\n" + 
      "#\t2\t.\t1\t1\t\n" + 
      "#\t2\t.\t.\t.\t\n";
    Juego juego = partida();
    assertEquals(TABLERO_PRIMER_CLICK, juego.toString());
  }

  @Test 
  void testToStringDerrota() { //TODO

  }

  @Test 
  void testToStringVictoria() { //TODO

  }

  @Test 
  void testMismaSeed() {
    Juego juego1 = partida();
    Juego juego2 = partida();
    assertEquals(juego1.toString(), juego2.toString());
  }

  @Test 
  void testMismaSeedDistintoPrimerClick() {
    Juego juego1 = partida();
    Juego juego2 = new Juego(TAMANO, MINAS, SEED);
    juego2.clickDesp(0, 0);
    assertNotEquals(juego1.toString(), juego2.toString());
  }

  @Test 
  void testDistintaSeed() {
    Juego juego1 = partida();
    Juego juego2 = new Juego(TAMANO, MINAS, SEED + 1);
    juego2.clickDesp(PRIMER_CLICK.y, PRIMER_CLICK.x);
    assertNotEquals(juego1.toString(), juego2.toString());
  }
}