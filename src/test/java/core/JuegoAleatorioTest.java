package core;

import java.awt.Point;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import core.Juego.Jugada;
import core.Juego.Resultado;

public class JuegoAleatorioTest {
  private static final Random RANDOM = new Random();
  private static final int SEMILLAS = 30;
  private static final int MAX_TAM = 50;
  private static final int[] TAMANOS = {RANDOM.nextInt(4, MAX_TAM), RANDOM.nextInt(4, MAX_TAM), RANDOM.nextInt(4, MAX_TAM), RANDOM.nextInt(4, MAX_TAM)};
  private static final int NUM_TAM = TAMANOS.length;
  private static final int[] MINAS = {RANDOM.nextInt(TAMANOS[0]*TAMANOS[0]-9)+1, RANDOM.nextInt(TAMANOS[1]*TAMANOS[1]-9)+1, RANDOM.nextInt(TAMANOS[2]*TAMANOS[2]-9)+1, RANDOM.nextInt(TAMANOS[3]*TAMANOS[3]-9)+1};

  private static Juego partida(int tam, int minas, long seed) {
    Random azar = new Random(~seed);
    Juego juego = new Juego(tam, minas, seed);
    juego.clickDesp(azar.nextInt(tam), azar.nextInt(tam));
    return juego;
  }

  private static Juego partida(int indice) {
    return partida(TAMANOS[indice], MINAS[indice], RANDOM.nextLong());
  }

  private static Juego[][] partidas() {
    Juego[][] res = new Juego[SEMILLAS][NUM_TAM];
    for (int i = 0; i < SEMILLAS; i++){
      for (int j = 0; j < NUM_TAM; j++){
        res[i][j] = partida(j);
      }
    }
    return res;
  }

  private static String id(int n, int minas, long seed) {
    return "n = " + n + ", minas = " + minas + ", seed = " + seed;
  }

  private static boolean dentro(int fila, int columna, int n) {
    return fila >= 0 && fila < n && columna >= 0 && columna < n;
  }

  private static Point buscar(Juego juego, int tam, Predicate<Casilla> cond) {
    for (int i = 0; i < tam; i++){
      for (int j = 0; j < tam; j++){
        if (cond.test(juego.getCasilla(i, j))){ 
          return new Point(j, i);
        }
      }
    }
    return null;
  }

  private static List<Point> vecinos(int tam, int fila, int columna) {
    List<Point> res = new ArrayList<>();
    for (int i = -1; i <= 1; i++) {
      for (int j = -1; j <= 1; j++) {
        if ((i != 0 || j != 0) && dentro(fila + i, columna + j, tam)) {
          res.add(new Point(columna + j, fila + i));
        }
      }
    }
    return res;
  }

  private static Point casillaVecinaOculta(Juego juego, int tam, int fila, int columna) {
    for (Point v : vecinos(tam, fila, columna)){
      if (juego.getCasilla(v.y, v.x).esOculta() && !juego.getCasilla(v.y, v.x).hayMina()){
        return v;
      }
    }
    return null;
  }

  private static boolean[][] visibles(Juego juego, int tam) {
    boolean[][] res = new boolean[tam][tam];
    for (int i = 0; i < tam; i++) {
      for (int j = 0; j < tam; j++) {
        res[i][j] = juego.getCasilla(i, j).esVisible();
      }
    }
    return res;
  }

  private static Set<Point> despejadas(boolean[][] antes, boolean[][] despues) {
    Set<Point> res = new HashSet<>();
    for (int i = 0; i < antes.length; i++) {
      for (int j = 0; j < antes.length; j++) {
        if (!antes[i][j] && despues[i][j]) {
          res.add(new Point(j, i));
        }
      }
    }
    return res;
  }

  @Test 
  void testConstructor() {
    for (int j = 0; j < NUM_TAM; j++){
      int tam = TAMANOS[j], minas = MINAS[j], seed = RANDOM.nextInt();
      Juego juego = assertDoesNotThrow(() -> new Juego(tam, minas, seed), id(tam, minas, seed));
      assertFalse(juego.haTerminado(), id(tam, minas, seed));
      assertTrue(juego.getPrimerClick(), id(tam, minas, seed));
    }
  }

  @Test 
  void testConstructorInvalido() {
    for (int j = 0; j < NUM_TAM; j++){
      int tam = TAMANOS[j], minas = MINAS[j], seed = RANDOM.nextInt();
      assertThrows(IllegalArgumentException.class, () -> new Juego(tam, 0, seed), id(tam, minas, seed));
      assertThrows(IllegalArgumentException.class, () -> new Juego(tam, -3, seed), id(tam, minas, seed));
      assertThrows(IllegalArgumentException.class, () -> new Juego(3, minas, seed), id(tam, minas, seed));
      assertThrows(IllegalArgumentException.class, () -> new Juego(tam, tam*tam, seed), id(tam, minas, seed));
    }
  }

  @Test 
  void testPrimerClick() {
    for (int i = 0; i < SEMILLAS; i++){
      for (int j = 0; j < NUM_TAM; j++){
        int tam = TAMANOS[j];
        int x = RANDOM.nextInt(0, tam), y = RANDOM.nextInt(0, tam);
        Juego juego = new Juego(tam, MINAS[j]);
        String msg = id(tam, MINAS[j], juego.getSeed());
        assertTrue(juego.getPrimerClick(), msg);
        Jugada jugada = juego.clickDesp(y, x);
        assertTrue(Resultado.HUECO == jugada.resultado() || Resultado.VICTORIA == jugada.resultado(), msg);
        assertTrue(juego.getCasilla(y, x).esVacia(), msg);
        assertFalse(juego.getPrimerClick(), msg);
        assertEquals(Resultado.NADA, juego.clickDesp(y, x).resultado(), msg);
        List<Point> lista = jugada.despejadas();
        Set<Point> visiblesAhora = despejadas(new boolean[tam][tam], visibles(juego, tam));
        assertEquals(visiblesAhora, new HashSet<>(lista), msg);
        Set<Point> centro = new HashSet<>();
        for (int k = -1; k <= 1; k++){
          for (int l = -1; l <= 1; l++){
            if (dentro(y + k, x + l, tam)){
              centro.add(new Point(x + l, y + k));
              assertTrue(juego.getCasilla(y + k, x + l).esVisible(), msg);
              assertFalse(juego.getCasilla(y + k, x + l).hayMina(), msg);
            }
          }
        }
        assertTrue(lista.containsAll(centro), msg);
      }
    }
  }

  @Test 
  void testPrimerClickNoIzquierdo() {
    for (int i = 0; i < SEMILLAS; i++){
      for (int j = 0; j < NUM_TAM; j++){
        int tam = TAMANOS[j];
        Juego juego = new Juego(tam, MINAS[j]);
        String msg = id(tam, MINAS[j], juego.getSeed());
        assertFalse(juego.clickBanderilla(RANDOM.nextInt(0, tam), RANDOM.nextInt(0, tam)), msg);
        assertEquals(Resultado.NADA, juego.clickCentral(RANDOM.nextInt(0, tam), RANDOM.nextInt(0, tam)).resultado(), msg);
        assertFalse(juego.pausar(), msg);
        assertFalse(juego.despausar(), msg);
      }
    }
  }

  @Test 
  void testClickFueraDeLimites() {
    for (int j = 0; j < NUM_TAM; j++){
      int tamano = TAMANOS[j];
      Juego juego = new Juego(tamano, MINAS[j]);
      assertThrows(IndexOutOfBoundsException.class, () -> juego.clickDesp(tamano, 0));
      assertThrows(IndexOutOfBoundsException.class, () -> juego.clickBanderilla(0, tamano));
      assertThrows(IndexOutOfBoundsException.class, () -> juego.clickCentral(-1, 0));
      assertThrows(IndexOutOfBoundsException.class, () -> juego.clickDesp(0, -1));
    }
  }

  @Test 
  void testContarMinas() { 
    Juego[][] juego = partidas();
    for (int i = 0; i < SEMILLAS; i++){
      for (int j = 0; j < NUM_TAM; j++){
        int contadorMinas = 0;
        for (int k = 0; k < TAMANOS[j]; k++){
          for (int l = 0; l < TAMANOS[j]; l++){
            if (juego[i][j].getCasilla(k, l).hayMina()){
              contadorMinas++;
            }
          }
        }
        assertEquals(MINAS[j], contadorMinas, id(TAMANOS[j], MINAS[j], juego[i][j].getSeed()));
      }
    }
  }

  @Test
  void testContarNumeros(){ 
    Juego[][] juegos = partidas();
    for (int i = 0; i < SEMILLAS; i++) {
      for (int j = 0; j < NUM_TAM; j++) {
        Juego juego = juegos[i][j];
        int tam = TAMANOS[j];
        for (int k = 0; k < tam; k++) {
          for (int l = 0; l < tam; l++) {
            if (!juego.getCasilla(k, l).hayMina()){
              int vecinas = 0;
              for (Point v : vecinos(tam, k, l)) {
                if (juego.getCasilla(v.y, v.x).hayMina()){
                  vecinas++;
                }
              }
              assertEquals(vecinas, juego.getCasilla(k, l).getNum(), id(tam, MINAS[j], juego.getSeed()));
            }
          }
        }
      }
    }
  }

  @Test 
  void testClick() {
    Juego[][] juegos = partidas();
    for (int i = 0; i < SEMILLAS; i++){
      for (int j = 0; j < NUM_TAM; j++){
        int tam = TAMANOS[j];
        Juego juego = juegos[i][j];
        String msg = id(tam, MINAS[j], juego.getSeed());
        if (!juego.haTerminado()){
          Jugada jugada = null;
          for (int k = 0; k < tam; k++){
            for (int l = 0; l < tam; l++){
              Casilla casilla = juego.getCasilla(k, l);
              if (casilla.esOculta() && !casilla.hayMina()){
                boolean[][] antes = casilla.esVacia() ? visibles(juego, tam) : null;
                assertFalse(juego.getNum(k, l) >= 0, msg);
                assertTrue(juego.getCasilla(k, l).getNum() >= 0, msg);
                jugada = juego.clickDesp(k, l);
                assertTrue(juego.getNum(k, l) >= 0, msg);
                if (!casilla.esVacia()){
                  assertTrue(Resultado.SEGUIR == jugada.resultado() || Resultado.VICTORIA == jugada.resultado(), msg);
                  assertEquals(List.of(new Point(l, k)), jugada.despejadas(), msg);
                }
                else {
                  assertTrue(Resultado.HUECO == jugada.resultado() || Resultado.VICTORIA == jugada.resultado(), msg);
                  assertEquals(despejadas(antes, visibles(juego, tam)), new HashSet<Point>(jugada.despejadas()), msg);
                  assertTrue(jugada.despejadas().contains(new Point(l, k)), msg);
                  for (Point v : vecinos(tam, k, l)) {
                    assertTrue(juego.getCasilla(v.y, v.x).esVisible(), msg);
                  }
                }
                assertTrue(casilla.esVisible(), msg);
                Jugada repetida = juego.clickDesp(k, l);
                assertEquals(Resultado.NADA, repetida.resultado(), msg);
                assertTrue(repetida.despejadas().isEmpty(), msg);
              }
            }
          }
          for (int k = 0; k < tam; k++){
            for (int l = 0; l < tam; l++){
              assertTrue(juego.getCasilla(k, l).esVisible() || juego.getCasilla(k, l).hayMina(), msg);
              assertEquals(Resultado.NADA, juego.clickDesp(k, l).resultado(), msg);
              assertEquals(Resultado.NADA, juego.clickCentral(k, l).resultado(), msg);
              assertFalse(juego.clickBanderilla(k, l), msg);
            }
          }
          assertEquals(Resultado.VICTORIA, jugada.resultado(), msg);
          assertTrue(juego.haTerminado(), msg);
        }
      }
    }
  }

  @Test 
  void testPonerBanderilla() {
    Juego[][] juegos = partidas();
    for (int i = 0; i < SEMILLAS; i++){
      for (int j = 0; j < NUM_TAM; j++){
        Juego juego = juegos[i][j];
        String msg = id(TAMANOS[j], MINAS[j], juego.getSeed());
        assertEquals(MINAS[j], juego.getBanderillasRestantes(), msg);
        if (!juego.haTerminado()){
          for (int k = 0; k < TAMANOS[j]; k++){
            for (int l = 0; l < TAMANOS[j]; l++){
              Casilla casilla = juego.getCasilla(k, l);
              if (casilla.esVisible()) {
                assertFalse(juego.clickBanderilla(k, l), msg);
              }
              else {
                assertTrue(juego.clickBanderilla(k, l), msg);
                assertTrue(casilla.esBanderilla(), msg);
                assertFalse(casilla.esVisible(), msg);
                assertEquals(MINAS[j]-1, juego.getBanderillasRestantes(), msg);

                assertTrue(juego.clickBanderilla(k, l), msg);
              }
              assertFalse(casilla.esBanderilla(), msg);
              assertEquals(MINAS[j], juego.getBanderillasRestantes(), msg);
            }
          }
        }
      }
    }
  }

  @Test 
  void testLimiteBanderillas() {
    Juego[][] juegos = partidas();
    for (int i = 0; i < SEMILLAS; i++){
      for (int j = 0; j < NUM_TAM; j++){
        Juego juego = juegos[i][j];
        String msg = id(TAMANOS[j], MINAS[j], juego.getSeed());
        if (!juego.haTerminado()){
          Point primera = null, sobrante = null;
          for (int k = 0; k < TAMANOS[j] && sobrante == null; k++){
            for (int l = 0; l < TAMANOS[j] && sobrante == null; l++){
              if (juego.getCasilla(k, l).esOculta()) {
                if (juego.getBanderillasRestantes() == 0){
                  sobrante = new Point(l, k);
                }
                else {
                  assertTrue(juego.clickBanderilla(k, l), msg);
                  if (primera == null){
                    primera = new Point(l, k);
                  }
                }
              }
            }
          }
          assertEquals(0, juego.getBanderillasRestantes(), msg);
          if (sobrante != null){
            assertFalse(juego.clickBanderilla(sobrante.y, sobrante.x), msg);
            assertTrue(juego.clickBanderilla(primera.y, primera.x), msg);
            assertTrue(juego.clickBanderilla(sobrante.y, sobrante.x), msg);
          }
        }
      }
    }
  }

  @Test 
  void testClickEnBanderilla() {
    Juego[][] juegos = partidas();
    for (int i = 0; i < SEMILLAS; i++){
      for (int j = 0; j < NUM_TAM; j++){
        Juego juego = juegos[i][j];
        String msg = id(TAMANOS[j], MINAS[j], juego.getSeed());
        if (!juego.haTerminado()){
          Point p = buscar(juego, TAMANOS[j], c -> c.esOculta());
          assertNotNull(p, msg);
          assertTrue(juego.clickBanderilla(p.y, p.x), msg);
          assertEquals(Resultado.NADA, juego.clickDesp(p.y, p.x).resultado(), msg);
          assertTrue(juego.clickBanderilla(p.y, p.x), msg);
          assertNotEquals(Resultado.NADA, juego.clickDesp(p.y, p.x).resultado(), msg);
        }
      }
    }
  }

  @Test 
  void testBanderillaEnHueco() {
    Juego[][] juegos = partidas();
    for (int i = 0; i < SEMILLAS; i++){
      for (int j = 0; j < NUM_TAM; j++){
        Juego juego = juegos[i][j];
        String msg = id(TAMANOS[j], MINAS[j], juego.getSeed());
        if (!juego.haTerminado()){
          Point p = buscar(juego, TAMANOS[j], c -> c.esOculta() && c.esVacia() && !c.hayMina());
          if (p != null){
            for (Point v : vecinos(TAMANOS[j], p.y, p.x)){
              juego.clickBanderilla(v.y, v.x);
            }
            assertTrue(juego.getBanderillasRestantes() < MINAS[j], msg);
            juego.clickDesp(p.y, p.x);
            assertEquals(MINAS[j], juego.getBanderillasRestantes(), msg); 
          }
        }
      }
    }
  }

  @Test 
  void testClickCentral() {
    Juego[][] juegos = partidas();
    for (int i = 0; i < SEMILLAS; i++){
      for (int j = 0; j < NUM_TAM; j++){
        int tam = TAMANOS[j];
        Juego juego = juegos[i][j];
        String msg = id(tam, MINAS[j], juego.getSeed());
        for (int k = 0; k < tam && !juego.haTerminado(); k++){
          for (int l = 0; l < tam && !juego.haTerminado(); l++){
            if (juego.getNum(k, l) > 0) {
              boolean habiaVecinaOculta = casillaVecinaOculta(juego, tam, k, l) != null;
              boolean[][] antes = habiaVecinaOculta ? visibles(juego, tam) : null;
              List<Point> vecinos = vecinos(tam, k, l);
              for (Point v : vecinos){
                if (juego.getCasilla(v.y, v.x).hayMina() && !juego.getCasilla(v.y, v.x).esBanderilla()){
                  assertTrue(juego.clickBanderilla(v.y, v.x), msg);
                }
              }
              Jugada jugada = juego.clickCentral(k, l);
              if (habiaVecinaOculta){
                assertTrue(Resultado.HUECO == jugada.resultado() || Resultado.VICTORIA == jugada.resultado(), msg);
                assertEquals(despejadas(antes, visibles(juego, tam)), new HashSet<Point>(jugada.despejadas()), msg);
              }
              else {
                assertTrue(Resultado.NADA == jugada.resultado(), msg);
                assertTrue(jugada.despejadas().isEmpty(), msg);
              }
              assertEquals(Resultado.NADA, juego.clickCentral(k, l).resultado(), msg);
              for (Point v : vecinos){
                if (juego.getCasilla(v.y, v.x).hayMina()){
                  assertTrue(juego.getCasilla(v.y, v.x).esBanderilla(), msg);
                }
                else {
                  assertTrue(juego.getCasilla(v.y, v.x).esVisible(), msg);
                }
              }
            }
            else {
              assertEquals(Resultado.NADA, juego.clickCentral(k, l).resultado(), msg);
            }
          }
        }
      }
    }
  }

  @Test 
  void testClickCentralMalNumBanderillas() {
    Juego[][] juegos = partidas();
    for (int i = 0; i < SEMILLAS; i++){
      for (int j = 0; j < NUM_TAM; j++){
        Juego juego = juegos[i][j];
        String msg = id(TAMANOS[j], MINAS[j], juego.getSeed());
        if (!juego.haTerminado()){
          Point p = buscar(juego, TAMANOS[j], c -> c.esVisible() && !c.esVacia() && c.getNum() > 1);
          if (p != null){
            int contador = 0, num = juego.getNum(p.y, p.x);
            List<Point> vecinos = vecinos(TAMANOS[j], p.y, p.x);
            Jugada jugada;
            for (Point v : vecinos){
              if (contador <= num) {
                if (contador < num){
                  jugada = juego.clickCentral(p.y, p.x);
                  assertEquals(Resultado.NADA, jugada.resultado(), msg);
                  assertTrue(jugada.despejadas().isEmpty(), msg);
                }
                if (juego.clickBanderilla(v.y, v.x)){
                  contador++;
                }
              }
              else {
                jugada = juego.clickCentral(p.y, p.x);
                assertEquals(Resultado.NADA, jugada.resultado(), msg);
                assertTrue(jugada.despejadas().isEmpty(), msg);
              }
            }
          }
        }
      }
    }
  }

  @Test 
  void testDerrota() { 
    Juego[][] juegos = partidas();
    for (int i = 0; i < SEMILLAS; i++){
      for (int j = 0; j < NUM_TAM; j++){
        Juego juego = juegos[i][j];
        String msg = id(TAMANOS[j], MINAS[j], juego.getSeed());
        if (!juego.haTerminado()){
          Point p = buscar(juego, TAMANOS[j], c -> c.hayMina());
          assertNotNull(p, msg);
          assertFalse(juego.esMina(p.y, p.x), msg);
          boolean[][] antes = visibles(juego, TAMANOS[j]);
          Jugada jugada = juego.clickDesp(p.y, p.x);
          assertTrue(juego.esMina(p.y, p.x), msg);
          assertEquals(Resultado.DERROTA, jugada.resultado(), msg);
          assertEquals(despejadas(antes, visibles(juego, TAMANOS[j])), new HashSet<>(jugada.despejadas()), msg);
          assertTrue(juego.haTerminado(), msg);
          assertEquals(juego.toStringDebug(), juego.toString(), msg);
          for (int k = 0; k < TAMANOS[j]; k++){
            for (int l = 0; l < TAMANOS[j]; l++){
              assertTrue(juego.getCasilla(k, l).esVisible(), msg);
              assertEquals(Resultado.NADA, juego.clickDesp(k, l).resultado(), msg);
              assertEquals(Resultado.NADA, juego.clickCentral(k, l).resultado(), msg);
              assertFalse(juego.clickBanderilla(k, l), msg);
            }
          }
        }
      }
    }
  }

  @Test 
  void testFallo() {
    Juego[][] juegos = partidas();
    for (int i = 0; i < SEMILLAS; i++){
      for (int j = 0; j < NUM_TAM; j++){
        Juego juego = juegos[i][j];
        String msg = id(TAMANOS[j], MINAS[j], juego.getSeed());
        if (!juego.haTerminado() && MINAS[j] > 1){
          Point mina = null, fallo = null, banderilla = null;
          for (int k = 0; k < TAMANOS[j] && (banderilla == null || fallo == null); k++){
            for (int l = 0; l < TAMANOS[j] && (banderilla == null || fallo == null); l++){
              if (juego.getCasilla(k, l).hayMina()){
                if (mina == null) {
                  mina = new Point(l, k);
                }
                else if (banderilla == null){
                  banderilla = new Point(l, k);
                }
              }
              else if (!juego.getCasilla(k, l).hayMina() && juego.getCasilla(k, l).esOculta() && fallo == null){
                fallo = new Point(l, k);
              }
            }
          }
          assertNotNull(mina, msg); assertNotNull(fallo, msg); assertNotNull(banderilla, msg);
          assertTrue(juego.clickBanderilla(fallo.y, fallo.x), msg);
          assertTrue(juego.clickBanderilla(banderilla.y, banderilla.x), msg);
          assertEquals(Resultado.DERROTA, juego.clickDesp(mina.y, mina.x).resultado(), msg);
          assertTrue(juego.getCasilla(fallo.y, fallo.x).esFallo(), msg);
          assertFalse(juego.getCasilla(fallo.y, fallo.x).esBanderilla(), msg);
          assertTrue(juego.getCasilla(banderilla.y, banderilla.x).esBanderilla(), msg);
          assertFalse(juego.getCasilla(banderilla.y, banderilla.x).esFallo(), msg);
        }
      }
    }
  }

  @Test 
  void testClickCentralDerrota() { //OBS: aunque se marcasen todas las minas, no asegura poder resolver el tablero con solo el click central
    Juego[][] juegos = partidas();
    for (int i = 0; i < SEMILLAS; i++){
      for (int j = 0; j < NUM_TAM; j++){
        Juego juego = juegos[i][j];
        String msg = id(TAMANOS[j], MINAS[j], juego.getSeed());
        if (!juego.haTerminado()){
          Point p = null, fallo = null;
          for (int k = 0; k < TAMANOS[j] && p == null; k++){
            for (int l = 0; l < TAMANOS[j] && p == null; l++){
              fallo = casillaVecinaOculta(juego, TAMANOS[j], k, l);
              if (juego.getNum(k, l) > 0 && fallo != null) {
                p = new Point(l, k);
              }
            }
          }
          if (p != null) {
            int num = juego.getNum(p.y, p.x);
            boolean[][] antes = visibles(juego, TAMANOS[j]);
            List<Point> vecinos = vecinos(TAMANOS[j], p.y, p.x);
            List<Point> aux = new ArrayList<Point>(); aux.add(fallo);
            assertTrue(num > 0, msg);
            assertTrue(juego.clickBanderilla(fallo.y, fallo.x), msg);
            for (int k = 0, cont = 1; k < vecinos.size() && cont < num; k++){
              Point v = vecinos.get(k);
              if (!fallo.equals(v) && juego.clickBanderilla(v.y, v.x)){
                aux.add(v);
                cont++;
              }
            }
            Jugada jugada = juego.clickCentral(p.y, p.x);
            Set<Point> despejadas = despejadas(antes, visibles(juego, TAMANOS[j])); despejadas.addAll(aux);
            assertEquals(Resultado.DERROTA, jugada.resultado(), msg);
            assertEquals(despejadas, new HashSet<Point>(jugada.despejadas()), msg);
            assertTrue(juego.haTerminado(), msg);
          }
        }
      }
    }
  }

  @Test
  void testPausar() throws InterruptedException{
    for (int j = 0; j < NUM_TAM; j++){
      Juego juego = partida(j);
      String msg = id(TAMANOS[j], MINAS[j], juego.getSeed());
      if (!juego.haTerminado()){
        assertFalse(juego.despausar(), msg);
        assertTrue(juego.pausar(), msg);
        assertFalse(juego.pausar(), msg);
        assertTrue(juego.despausar(), msg);
      }
    }
  }

  @Test
  void testPausarDerrota() throws InterruptedException{
    for (int j = 0; j < NUM_TAM; j++){
      Juego juego = partida(j);
      String msg = id(TAMANOS[j], MINAS[j], juego.getSeed());
      if (!juego.haTerminado()){
        Point p = buscar(juego, TAMANOS[j], c -> c.hayMina());
        assertEquals(Resultado.DERROTA, juego.clickDesp(p.y, p.x).resultado(), msg);
        assertFalse(juego.pausar(), msg);
        assertFalse(juego.despausar(), msg);
      }
    }
  }

  @Test
  void testTerminarNoPuedeEstarPausa() {
    for (int j = 0; j < NUM_TAM; j++){
      Juego juego = partida(j);
      String msg = id(TAMANOS[j], MINAS[j], juego.getSeed());
      if (!juego.haTerminado()){
        Point p = buscar(juego, TAMANOS[j], c -> c.hayMina());
        assertFalse(juego.haTerminado(), msg);
        juego.pausar();
        assertEquals(Resultado.NADA, juego.clickDesp(p.y, p.x).resultado(), msg);
        assertFalse(juego.clickBanderilla(p.y, p.x), msg);
        assertEquals(Resultado.NADA, juego.clickCentral(p.y, p.x).resultado(), msg);
        assertFalse(juego.haTerminado(), msg);
        juego.despausar();
        assertEquals(Resultado.DERROTA, juego.clickDesp(p.y, p.x).resultado(), msg);
        assertTrue(juego.haTerminado(), msg);
      }
    }
  }
}