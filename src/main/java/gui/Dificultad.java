package gui;

/**
 * Niveles de dificultad para la partida
 */
public enum Dificultad {
  FACIL(9, 10, 67), 
  NORMAL(16, 40, 38), 
  DIFICIL(22, 99, 27);

  public final int tamano, minas, celda;
  
  Dificultad(int tamano, int minas, int celda) {
    this.tamano = tamano;
    this.minas = minas;
    this.celda = celda;
  }
}