package core;

import java.awt.Point;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Random;

import core.Casilla.EstadoCasilla;

public class Juego {
  private final long seed;
  private final Casilla[][] tablero;
  private final int casillasFin;
  private final int minas;
  private final Random random;
  private int banderillas;
  private boolean primerClick = true;
  private boolean terminado = false;
  private int casillasDespejadas;
  private long tiempoActal;
  private long tiempoTotal;
  private boolean pausa = false;

  /**
   * Constructor
   * @param tamano tamaño del tablero
   * @param minas número de minas
   */
  public Juego(int tamano, int minas){
    this(tamano, minas, new Random().nextLong());
  }

  /**
   * Constructor con seed
   * @param tamano tamaño del tablero
   * @param minas número de minas
   * @param seed seed de la partida
   */
  public Juego(int tamano, int minas, long seed) {
    if (minas <= 0){
      throw new IllegalArgumentException("Parámetros de juego inválidos: " + minas + " <= 0");
    }
    if (tamano <= 3){
      throw new IllegalArgumentException("Parámetros de juego inválidos: " + tamano + " <= 3");
    }
    if (minas + 9 > tamano * tamano){
      throw new IllegalArgumentException("Parámetros de juego inválidos: No hay espacio para las minas (minas + 9 > tamano * tamano)");
    }
    this.seed = seed;
    this.minas = minas;
    casillasFin = tamano * tamano - minas;
    banderillas = minas;
    casillasDespejadas = 0;
    random = new Random(seed);
    tablero = new Casilla[tamano][tamano]; //Inicializo el tablero
    for (int i = 0; i < tamano; i++) {
      for (int j = 0; j < tamano; j++) {
        tablero[i][j] = new Casilla();
      }
    }
  }

  /**
   * Función auxiliar para saber la semilla que ha generado el tablero
   * @return la semilla del juego
   */
  protected long getSeed() {
    return seed;
  }

  /**
   * Despeja la {@link Casilla} (x,y) y devuelve la jugada
   * @param fila coordenada y
   * @param columna coordenada x
   * @return una {@link Jugada} con el {@link Resultado} y la lista de puntos despejados:
   * <ul>
   *   <li>{@code Resultado.NADA} si no se ha hecho nada</li>
   *   <li>{@code Resultado.DERROTA} si se ha despejado una mina</li>
   *   <li>{@code Resultado.VICTORIA} si se ha ganado la partida</li>
   *   <li>{@code Resultado.HUECO} si se ha despejado varias casillas al pulsar un hueco</li>
   *   <li>{@code Resultado.SEGUIR} si solo se ha despejado una casilla</li>
   * </ul>
   */
  public Jugada clickDesp(int fila, int columna) {
    List<Point> despejadas = new ArrayList<>();
    Casilla casilla = getCasilla(fila, columna); 
    //Caso en el que se pulsa una casilla no valida para despejar
    if (!casilla.esOculta() || pausa || terminado){
      return new Jugada(Resultado.NADA, despejadas);
    }
    //Caso en el que se pulsa una mina
    if (derrota(casilla, despejadas)){
      return new Jugada(Resultado.DERROTA, despejadas);
    }
    //Se genera el tablero con el primer click para que no puedas pulsar una mina al inicio
    if (primerClick){ 
      primerClick = false; //Solo pasa la 1ª vez
      excluirInicio(fila, columna, true);
      ponerMinas();
      excluirInicio(fila, columna, false);
      ponerNumeros();
      iniciarTimer();
    }
    despejarCasilla(casilla);
    despejadas.add(new Point(columna, fila));
    //Caso en el que se pulsa una casilla con un hueco
    if (casilla.esVacia()){
      expandirHuecos(fila, columna, despejadas);
      if (victoria()){
        return new Jugada(Resultado.VICTORIA, despejadas);
      }
      return new Jugada(Resultado.HUECO, despejadas);
    }
    //Caso en el que se gane la partida
    if (victoria()){
      return new Jugada(Resultado.VICTORIA, despejadas);
    }
    //Caso en el que se pulsa una casilla normal
    return new Jugada(Resultado.SEGUIR, despejadas);
  }

  /**
   * Click para poner o quitar una banderilla de una {@link Casilla}
   * @param fila coordenada y
   * @param columna coordenada x
   * @return {@code true} si pone o quita la banderilla, {@code false} e.o.c
   */
  public boolean clickBanderilla(int fila, int columna) {
    Casilla casilla = getCasilla(fila, columna);
    //No se pone banderilla si no se ha despejado con el primer click o si la partida ha terminado
    if (primerClick || casilla.esVisible() || pausa || terminado){ 
      return false;
    }
    //Caso en el que la casilla ya tiene una banderilla
    if (casilla.esBanderilla()) {
      casilla.setBanderilla(false);
      banderillas++;
      return true;
    }
    //Caso en el que no quedan más banderillas
    if (banderillas == 0){
      return false;
    }
    //Caso en el que la casilla no tiene una banderilla 
    casilla.setBanderilla(true);
    banderillas--;
    return true;
  }

  /**
   * Click para despejar adyacentes si la casilla (x,y) ya tiene todas sus minas localizadas
   * @param fila coordenada y
   * @param columna coordenada x
   * @return una {@link Jugada} con el {@link Resultado} y la lista de puntos despejados:
   * <ul>
   *   <li>{@code Resultado.NADA} si no se ha hecho nada</li>
   *   <li>{@code Resultado.DERROTA} si se ha despejado una mina</li>
   *   <li>{@code Resultado.VICTORIA} si se ha ganado la partida</li>
   *   <li>{@code Resultado.HUECO} si se ha despejado alguna casilla</li>
   * </ul>
   */
  public Jugada clickCentral(int fila, int columna){
    List<Point> despejadas = new ArrayList<>();
    Casilla casilla = getCasilla(fila, columna);
    int num = casilla.getNum();
    if (!casilla.esVisible() || num == 0 || num != contarBanderillas(fila, columna) || pausa || terminado){
      return new Jugada(Resultado.NADA, despejadas);
    }
    for (Point puntoVecino : puntosVecinos(fila, columna)){
      Casilla vecina = tablero[puntoVecino.y][puntoVecino.x];
      if (vecina.esOculta()){
        if (derrota(vecina, despejadas)){
          return new Jugada(Resultado.DERROTA, despejadas);
        }
        despejadas.add(new Point(puntoVecino.x, puntoVecino.y));
        despejarCasilla(vecina);
        if (vecina.esVacia()){
          expandirHuecos(puntoVecino.y, puntoVecino.x, despejadas);
        }
      }
    }
    return (despejadas.isEmpty()) ? new Jugada(Resultado.NADA, despejadas) : (victoria()) ? new Jugada(Resultado.VICTORIA, despejadas) : new Jugada(Resultado.HUECO, despejadas);
  }

  /**
   * Cuenta el número de casillas vecinas a (x,y) que tengan banderilla
   * @param fila coordenada y
   * @param columna coordenada x
   * @return el número de banderillas vecinas
   */
  private int contarBanderillas(int fila, int columna){
    int res = 0;
    for (Casilla casilla : vecinos(fila, columna)){
      if (casilla.esBanderilla()){
        res++;
      }
    }
    return res;
  }

  /**
   * Devuelve la {@link Casilla} en la posicion (x,y)
   * @param fila coordenada y
   * @param columna coordenada x
   * @return la {@link Casilla} en la posicion (x,y)
   * @throws IndexOutOfBoundsException
   */
  protected Casilla getCasilla (int fila, int columna) {
    if (!esCasillaValida(fila, columna)) {
      throw new IndexOutOfBoundsException();
    }
    return tablero[fila][columna];
  }

  /**
   * Comprueba si se ha ganado
   * @return {@code true} si se ha ganado, {@code false} e.o.c
   */
  private boolean victoria (){
    if (casillasDespejadas == casillasFin){
      terminar();
      return true;
    }
    return false;
  }

  /**
   * Comprueba si se ha perdido
   * @param casilla {@link Casilla} a comprobar
   * @param despejadas {@code List} con las casillas despejadas
   * @return {@code true} si se ha perdido, {@code false} e.o.c
   */
  private boolean derrota (Casilla casilla, List<Point> despejadas){
    if (casilla.hayMina()) {
      despejarTablero(despejadas);
      terminar();
      return true;
    }
    return false;
  }

  /**
   * Función auxiliar para parar el timer al terminar la partida
   */
  private void terminar() {
    tiempoTotal += System.nanoTime() - tiempoActal;
    terminado = true;
  }

  /**
   * Verifica si la {@link Casilla} (x,y) esta dentro de los limites del tablero
   * @param fila coordenada y
   * @param columna coordenada x
   * @return {@code true} si es válida, {@code false} e.o.c
   */
  private boolean esCasillaValida(int fila, int columna) {
    return fila > -1 && fila < tablero.length && columna > -1 && columna < tablero[0].length;
  }

  /**
   * Calcula las coordenadas de los vecinos de la {@link Casilla} (x,y)
   * @param fila coordenada y
   * @param columna coordenada x
   * @return un {@code List<Point>} con las coordenadas de los vecinos de (x,y)
   */
  private List<Point> puntosVecinos (int fila, int columna){
    List<Point> res = new ArrayList<>(); 
    for (int i = -1; i <= 1; i++){
      for (int j = -1; j <= 1; j++){
        if (esCasillaValida(fila + i, columna + j)){
          res.add(new Point(columna + j, fila + i));
        }
      }
    }
    return res;
  }

  /**
   * Calcula los vecinos de la {@link Casilla} (x,y)
   * @param fila coordenada y
   * @param columna coordenada x
   * @return un {@code List<Casilla>} con las {@link Casilla} vecinas a (x,y)
   */
  private List<Casilla> vecinos (int fila, int columna){
    List<Casilla> res = new ArrayList<>(); 
    for (Point punto : puntosVecinos(fila, columna)){
      res.add(tablero[punto.y][punto.x]);
    }
    return res;
  }

  /**
   * Rodea de minas alrededor de la {@link Casilla} (x,y). Si había minas, entonces se quitan
   * @param fila coorednada y
   * @param columna coordenada x
   * @param caso
   */
  private void excluirInicio(int fila, int columna, boolean caso) {
    for (Casilla casilla : vecinos(fila, columna)){
      casilla.setMina(caso);
    }
  }

  /**
   * Pone las minas de forma aleatoria
   */
  private void ponerMinas() {
    for (int i = 0; i < minas;){
      int fila = random.nextInt(tablero.length);
      int columna = random.nextInt(tablero[0].length);
      if (!tablero[fila][columna].hayMina()) { //Casilla sin mina
        tablero[fila][columna].setMina(true);
        i++;
      }
    }
  }

  /**
   * Asigna numeros dependiendo de las minas de alrededor. 
   * No se cuentan las {@link Casilla} con minas
   */
  private void ponerNumeros() {
    for (int i = 0; i < tablero.length; i++){
      for (int j = 0; j < tablero[i].length; j++){
        if (!tablero[i][j].hayMina()){ //No hay mina
          tablero[i][j].setNum(contarMinas(i, j));
        }
      }
    }
  }

  /**
   * Cuenta las minas alrededor de la {@link Casilla} (x,y)
   * @param fila coordenada y
   * @param columna coordenada x
   * @return número de minas alrededor de la {@link Casilla} (x,y)
   */
  private int contarMinas(int fila, int columna) {
    int res = 0;
    for (Casilla casilla : vecinos(fila, columna)){
      if (casilla.hayMina()){
        res++;
      }
    }
    return res;
  }

  /**
   * Hace visible todo el tablero
   */
  private void despejarTablero(List<Point> despejadas) {
    for (int i = 0; i < tablero.length; i++){
      for (int j = 0; j < tablero[i].length; j++){
        if (!tablero[i][j].esVisible()){
          despejadas.add(new Point(j, i));
          tablero[i][j].setFallo(); //Caso en el que se haya puesto una banderilla incorrecta
        }
      }
    } 
  }

  /**
   * Hace visible la {@link Casilla} y aumenta casillasDespejadas
   * @param casilla {@link Casilla} a despejar
   * @return {@code true} si no era visible, {@code false} e.o.c.
   * @see Casilla#setVisible()
   */
  private boolean despejarCasilla(Casilla casilla){
    if (casilla.esBanderilla()){
      casilla.setBanderilla(false);
      banderillas++;
    }
    if (casilla.setVisible()){
      casillasDespejadas++;
      return true;
    }
    return false;
  }

  /**
   * Expande los huecos vacios. Las casillas depejadas se guardan en una {@code List}
   * @param fila fila
   * @param columna columna
   */
  private void expandirHuecos(int fila, int columna, List<Point> despejadas) {
    Queue<Point> cola = new LinkedList<>();
    cola.add(new Point(columna, fila));
    while (!cola.isEmpty()){
      Point punto = cola.poll();
      for (int i = -1; i <= 1; i++){
        for (int j = -1; j <= 1; j++){
          int x = punto.x + i, y = punto.y + j;
          if (esCasillaValida(y, x)){
            Casilla casilla = tablero[y][x];
            if (despejarCasilla(casilla)) {
              despejadas.add(new Point(x, y));
              if (casilla.esVacia()) { //Se expande el hueco
                cola.add(new Point(x, y));
              }             
            }
          }
        }
      }
    }
  }

  /**
   * Inicia el timer tiempoActual
   */
  private void iniciarTimer() {
    tiempoActal = System.nanoTime();
    pausa = false;
  }

  /**
   * Pausa el timer interno
   * @return {@code true} si se ha podido pausar, {@code false} e.o.c.
   */
  public boolean pausar() {
    if (primerClick || pausa || terminado){
      return false;
    }
    pausa = true;
    tiempoTotal += System.nanoTime() - tiempoActal;
    return true;
  }

  /**
   * Despausa el timer interno
   * @return {@code true} si se ha podido despausar, {@code false} e.o.c.
   */
  public boolean despausar() {
    if (primerClick || !pausa){
      return false;
    }
    iniciarTimer();
    return true;
  }

  /**
   * Comprueba si se ha hecho algun click que despeje alguna casilla
   * @return primerClick
   */
  public boolean getPrimerClick() {
    return primerClick;
  }

  /**
   * Getter de las banderillas
   * @return nº de banderillas restantes
   */
  public int getBanderillasRestantes() {
    return banderillas;
  }

  /**
   * Getter para saber si la partida ha terminado
   * @return {@code true} si ha terminado la partida, {@code false} e.o.c
   */
  public boolean haTerminado(){
    return terminado;
  }

  /**
   * Devuelve el número de minas vecinas que tiene la casilla en la posición (x,y)
   * @param fila coordenada y
   * @param columna coordenada x
   * @return número de minas vecinas, o {@code -1} si la casilla no es visible
   */
  public int getNum(int fila, int columna) {
    if (!getCasilla(fila, columna).esVisible()){
      return -1;
    }
    return getCasilla(fila, columna).getNum();
  }

  /**
   * Devuelve el estado de la casilla en la posición (x,y)
   * @param fila coordenada y
   * @param columna coordenada x
   * @return {@link EstadoCasilla} estado
   */
  public EstadoCasilla getEstado(int fila, int columna) {
    return getCasilla(fila, columna).getEstado();
  }

  /**
   * Comprueba si la casilla en la posición (x,y) tiene una mina
   * @param fila coordenada y
   * @param columna coordenada x
   * @return {@code true} si hay casilla, {@code false} e.o.c.
   */
  public boolean esMina(int fila, int columna) {
    Casilla casilla = getCasilla(fila, columna);
    return casilla.esVisible() && casilla.hayMina();
  }

  /**
   * Getter del tiempo de partida
   * @return timer de la partida
   */
  public int getTiempo() {
    long res = tiempoTotal;
    if (!pausa && !primerClick && !terminado){
      res += System.nanoTime() - tiempoActal;
    }
    return (int) (res / 1_000_000_000L);
  }

  @Override 
  public String toString(){
    String res = "";
    for (int i = 0; i < tablero.length; i++){
      for(int j = 0; j < tablero[i].length; j++){
        res += tablero[i][j].toString() + "\t";
      }
      res += "\n";
    }
    return res;
  }

  /**
   * Función extra para ver todo el tablero despejado
   * @return un {@code String} del tablero revelado con el formato de {@link Juego#toString()} y {@link Casilla#toString()}
   */
  protected String toStringDebug() {
    String res = "";
    for (int i = 0; i < tablero.length; i++) {
      for (int j = 0; j < tablero[i].length; j++) {
        Casilla casilla = tablero[i][j];
        res += (casilla.hayMina() ? '*' : (casilla.getNum() == 0 ? '.' : ("" + casilla.getNum()))) + "\t";
      }
      res += "\n";
    }
    return res;
  }

  /**
   * Posibles estados de la partida tras hacer una jugada
   */
  public enum Resultado {
    DERROTA,
    VICTORIA,
    HUECO,
    SEGUIR,
    NADA
  }

  /**
   * Representa una jugada de buscaminas
   * @param resultado {@link Resultado} de la jugada
   * @param despejadas {@code List} de {@code Point} con las casillas despejadas en la jugada
   */
  public record Jugada(Resultado resultado, List<Point> despejadas) {
    public Jugada {
      despejadas = List.copyOf(despejadas);
    }
  }
}