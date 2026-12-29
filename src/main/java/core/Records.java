package core;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Properties;

import gui.Dificultad;

public class Records {
  private final File archivo;
  private final Properties records;

  /**
   * Clase para gestionar el archivo con los records
   * @param ruta al txt con los records
   */
  public Records(String ruta){
    archivo = new File(ruta);
    records = new Properties();
    if (archivo.exists()) {
      try (FileReader fr = new FileReader(archivo)) {
        records.load(fr);
      } 
      catch (IOException e) {
        e.printStackTrace();
      }
    }
  }

  /**
   * Devuelve los segundos del record actual
   * @param dificultad {@link Dificultad} a ver el record
   * @return los segundos del record
   */
  public int getRecord(Dificultad dificultad){
    return toInt(records.getProperty(dificultad.name()));
  }

  /**
   * Compara el nuevo tiempo con el record actual, y si es mejor, actualiza el record
   * @param dificultad {@link Dificultad} a comprobar el record
   * @param nuevo segundos del nuevo tiempo
   */
  public void registrarRecord(Dificultad dificultad, int nuevo){
    int antiguo = getRecord(dificultad);
    if (nuevo < antiguo || antiguo < 0){
      String nuevoRecord = toStr(nuevo);
      records.setProperty(dificultad.name(), nuevoRecord);
      try(FileWriter fw = new FileWriter(archivo)){
        records.store(fw, null);
      }
      catch (IOException e){
        e.printStackTrace();
      }
    }
  }

  /**
   * Parser del formato mm:ss a segundos
   * @param string {@code String} a parsear
   * @return {@code -1} si no cumple el formato, e.o.c el tiempo en segundos
   */
  public static int toInt(String string){
    if (string == null || !string.matches("\\d{2}:\\d{2}")){
      return -1;
    }
    String[] partes = string.split(":");
    int min = Integer.parseInt(partes[0]);
    int seg = Integer.parseInt(partes[1]);
    return (seg < 60) ? min * 60 + seg : -1;
  }

  /**
   * Parser de segundos al formato mm:ss
   * @param segundos {@code int} a parsear
   * @return {@code String} de los segundos en formato mm:ss
   */
  public static String toStr(int segundos){
    return (segundos < 0) ? "___" : String.format("%02d:%02d", segundos / 60, segundos % 60);
  }
}