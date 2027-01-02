package gui;

import javax.swing.*;

import core.Juego;
import core.Records;
import core.Casilla.EstadoCasilla;
import core.Juego.Jugada;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.List;
import java.util.Random;

public class BuscaminasGUI {
  private static final Color VERDE_CLARITO = new Color(93, 209, 73);
  private static final Color VERDE_CLARITO_HOVER = aclarar(VERDE_CLARITO, 0.15f);
  private static final Color VERDE_OSCURO = new Color(61, 167, 42);
  private static final Color VERDE_OSCURO_HOVER = aclarar(VERDE_OSCURO, 0.15f);
  private static final Color VERDE_PANEL_SUPERIOR = new Color(23, 94, 48);
  private static final Color VERDE_PASTEL_CLARO = new Color(198, 241, 213);
  private static final Color VERDE_PASTEL_OSCURO = new Color(33, 131, 67);
  private static final Color MARRON_CLARITO = new Color(229, 194, 159);
  private static final Color MARRON_CLARITO_HOVER = aclarar(MARRON_CLARITO, 0.15f);
  private static final Color MARRON_OSCURO = new Color(215, 184, 153);
  private static final Color MARRON_OSCURO_HOVER = aclarar(MARRON_OSCURO, 0.15f);
  private static final Color CIAN = new Color(159, 159, 229);
  private static final Color VERDE = new Color(73, 209, 121);
  private static final Color ROJO = new Color(209, 73, 93);
  private static final Color MORADO = new Color(121, 73, 209);
  private static final Color AZUL = new Color(73, 93, 209);

  private final JFrame ventana;
  private final  JComboBox<Dificultad> reinicio;
  private final HashMap<String, ImageIcon> cacheImagenes = new HashMap<>();
  private final Records registroRecords;
  private JButton [][] botones;
  private JLabel imagen1;
  private JLabel imagen2;
  private JLabel labelTimer;
  private Juego juego;
  private Timer timer;
  private Dificultad dificultad;
  private static final String[] rutas = {
    "/Imagenes/Cero.png", 
    "/Imagenes/Uno.png", 
    "/Imagenes/Dos.png", 
    "/Imagenes/Tres.png", 
    "/Imagenes/Cuatro.png", 
    "/Imagenes/Cinco.png", 
    "/Imagenes/Seis.png", 
    "/Imagenes/Siete.png", 
    "/Imagenes/Ocho.png", 
    "/Imagenes/Nueve.png"
  };

  /**
   * Inicializa la selección de dificultad
   */
  public BuscaminasGUI (Records registroRecords) {
    this.registroRecords = registroRecords;
    reinicio = crearComboBox();
    JPanel fondo = crearPantallaInicio();

    //Inicializacion de la ventana
    ventana = new JFrame("Buscaminas");       
    ventana.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); 
    ventana.setLayout(new BorderLayout());  
    ventana.getContentPane().setPreferredSize(new Dimension(1080, 720));
    ventana.pack();
    ventana.setLocationRelativeTo(null); //OBS: si se llama despues de darle tamaño se centra
    ventana.addWindowListener(new WindowAdapter() {
      @Override
      public void windowClosing(WindowEvent e) {
        if (timer != null) {
          timer.stop();
        }
      }
    });
    
    //Icono de la ventana
    java.net.URL iconURL = getClass().getResource("/Imagenes/Buscaminas_Icono.png");
    if (iconURL == null) {
      System.err.println("Couldn't find file: /Imagenes/Buscaminas_Icono.png");
    }
    else {
      ventana.setIconImage(new ImageIcon(iconURL).getImage());
    }

    //Se añade todo a la ventana
    ventana.add(fondo, BorderLayout.CENTER);   
    ventana.revalidate();  //Actualiza la ventana
    ventana.setVisible(true);
  }

  /**
   * Función auxiliar para inicializar el JComboBox de las dificultades
   * @return {@code JComboBox<Dificultad>} inizializado
   */
  private JComboBox<Dificultad> crearComboBox() {
    JComboBox<Dificultad> combo = new JComboBox<>(Dificultad.values());
    combo.setPreferredSize(new Dimension(145, 40));
    combo.setFont(new Font("Rockwell", Font.BOLD, 20));
    combo.setFocusable(false);
    combo.setOpaque(true);
    combo.getComponent(0).setBackground(VERDE_PASTEL_OSCURO);

    combo.setBorder(BorderFactory.createLineBorder(VERDE_PANEL_SUPERIOR, 2));
    combo.setBackground(VERDE_PASTEL_OSCURO);
    combo.setForeground(Color.WHITE);
    combo.addActionListener(e -> inicializar((Dificultad) combo.getSelectedItem()));
    //Crea un render para que el texto del JComboBox esté centrado
    DefaultListCellRenderer renderer = new DefaultListCellRenderer();
    renderer.setHorizontalAlignment(SwingConstants.CENTER);
    combo.setRenderer(renderer);
    return combo;
  }

  /**
   * Función auxiliar que crea la pantalla de inicio
   * @return {@code JPanel} inicializado de la pantalla de inicio
   */
  private JPanel crearPantallaInicio(){
    GridBagConstraints gbc = new GridBagConstraints();
    JPanel fondo = crearFondo();
    JPanel tarjeta = new JPanel(new GridBagLayout()) { // Tarjeta en el centro con el texto de la pantalla inicial
      @Override
      protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(255, 255, 255, 255));
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 40, 40);
        super.paintComponent(g);
      }
    };
    tarjeta.setOpaque(false);
    tarjeta.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50)); //Borde de relleno para que las cosas no esten en los bordes

    //Título de selector de dificultad  
    JLabel titulo = new JLabel("BUSCAMINAS", JLabel.CENTER);
    titulo.setFont(new Font("Javanese Text", Font.BOLD, 55));
    titulo.setForeground(VERDE_PANEL_SUPERIOR);
    gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 3; gbc.insets = new Insets(0, 0, 4, 0);
    tarjeta.add(titulo, gbc);

    //Mensaje del selector de dificultad
    JLabel mensaje = new JLabel("Seleccione la dificultad", JLabel.CENTER);
    mensaje.setFont(new Font("Javanese Text", Font.BOLD, 25));
    gbc.gridy = 1; gbc.insets = new Insets(0, 0, 28, 0);
    tarjeta.add(mensaje, gbc);
    fondo.add(tarjeta);

    Color[] colores = {VERDE_CLARITO, AZUL, ROJO};
    gbc.gridwidth = 1;
    for (Dificultad d : Dificultad.values()) {
      gbc.gridx = d.ordinal();
      gbc.gridy = 2; gbc.insets = new Insets(0, 14, 0, 14);
      tarjeta.add(botonesDificultad(colores[d.ordinal()], d), gbc);
      gbc.gridy = 3; gbc.insets = new Insets(14, 14, 0, 14);
      tarjeta.add(etiquetasRecords(d), gbc);
    }
    return fondo;
  }

  /**
   * Función auxiliar que crea un fondo de cuadricula verde
   * @return {@code JPanel} con la cuadricula como fondo
   */
  private JPanel crearFondo() {
    Random random = new Random();
    return new JPanel(new GridBagLayout()) {
      @Override
      protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        final int lado = Dificultad.FACIL.celda;
        g.setFont(new Font("Dialog", 0, lado));
        for (int y = 0; y * lado < getHeight(); y++) {
          for (int x = 0; x * lado < getWidth(); x++) {
            g.setColor(colorTablero(y, x, VERDE_CLARITO, VERDE_OSCURO));
            g.fillRect(x * lado, y * lado, lado, lado);
            if (random.nextDouble() <= 0.025d){
              int drawX = x * lado + Math.max(0, (lado - g.getFontMetrics().stringWidth("🚩"))/2); //offsets para centrar las banderillas en las casillas
              int drawY = y * lado + lado - lado/8;
              g.setColor(ROJO);
              g.drawString("🚩", drawX, drawY);
            }
          }
        }
      }
    };
  }

  /**
   * Función auxiliar para crear los botones de las dificultades
   * @param color {@code Color} del botón
   * @param dif {@link Dificultad} del botón
   * @return el nuevo {@code JButton}
   */
  private JButton botonesDificultad(Color color, Dificultad dif) {
    JButton boton = new JButton(dif.toString());
    boton.setBackground(color);
    boton.setFont(new Font("Rockwell", Font.BOLD, 18));
    boton.setForeground(Color.BLACK);
    boton.setPreferredSize(new Dimension(150, 45));
    boton.setFocusable(false); //Deshabilitar el enfoque
    boton.addActionListener(e -> reinicio.setSelectedItem(dif));
    return boton;
  }

  /**
   * Función auxiliar para añadir los records de cada dificultad a la pantalla de inicio
   * @param dif {@link Dificultad} para el record
   * @return {@code JLabel} con el record para la dificultad dada
   */
  private JLabel etiquetasRecords(Dificultad dif){
    JLabel record = new JLabel("🏆 " + Records.toStr(registroRecords.getRecord(dif)));
    record.setFont(new Font("Dialog", Font.BOLD, 14));
    record.setForeground(VERDE_PANEL_SUPERIOR);
    return record;
  }

  /**
   * Se inicializa el juego
   * @param opcion {@link Dificultad} seleccionada
   */
  private void inicializar(Dificultad opcion) {
    ventana.getContentPane().removeAll(); //Limpio la ventana
    if (timer != null){ //Reiniciar contador si la partida anterior se ha terminado
      timer.stop();
    }
    this.dificultad = opcion;
    int tamano = opcion.tamano, tamanoCasilla = opcion.celda, minas = opcion.minas;
    int dimension = tamano * tamanoCasilla;
    juego = new Juego(tamano, minas);

    //Elementos de la escena
    JPanel panelPrincipal = new JPanel(new GridLayout(tamano, tamano));//Botones (centro) 
    JPanel contenedor = new JPanel(new GridBagLayout()) {//Contenedor auxiliar para panel y que respeten las casillas su tamaño
      @Override
      protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        GradientPaint degradado = new GradientPaint(
          0, 0, VERDE_PASTEL_CLARO,              // esquina superior izquierda
          getWidth(), getHeight(), VERDE_PASTEL_OSCURO  // esquina inferior derecha
        );
        g2d.setPaint(degradado);
        g2d.fillRect(0, 0, getWidth(), getHeight());
      }
    };
    botones = new JButton[tamano][tamano]; //Array con los botones (casillas)

    JPanel panelSuperior = new JPanel(new BorderLayout()); 
    JPanel panelCentro = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 0)); // respeta el tamaño de cada uno
    JLabel etiquetaBanderillas = new JLabel("", JLabel.LEFT);
    JPanel panelBanderillas = new JPanel(new GridBagLayout());
    JPanel leftPanel = new JPanel(new GridBagLayout());
    JButton pausa = new JButton();
    imagen1 = new JLabel();
    imagen2 = new JLabel();
    labelTimer = new JLabel("00:00", JLabel.CENTER);

    panelPrincipal.setPreferredSize(new Dimension(dimension, dimension));

    contenedor.add(panelPrincipal);

    panelSuperior.setBackground(VERDE_PANEL_SUPERIOR);
    panelSuperior.add(leftPanel, BorderLayout.WEST);
    panelSuperior.add(panelBanderillas, BorderLayout.EAST);
    panelSuperior.add(panelCentro, BorderLayout.CENTER);

    panelCentro.setOpaque(false);
    panelCentro.add(labelTimer);
    panelCentro.add(pausa);

    etiquetaBanderillas.setPreferredSize(new Dimension(60, 60));
    etiquetaBanderillas.setIcon(getImageIcon("/Imagenes/Banderilla.png", 50, 50));

    imagen1.setPreferredSize(new Dimension(60, 60));
    imagen2.setPreferredSize(new Dimension(60, 60));

    panelBanderillas.setBackground(VERDE_PANEL_SUPERIOR);
    panelBanderillas.add(etiquetaBanderillas);
    panelBanderillas.add(imagen1);
    panelBanderillas.add(imagen2);

    labelTimer.setFont(new Font("Bauhaus 93", Font.BOLD, 32));
    labelTimer.setForeground(Color.WHITE);
    labelTimer.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0)); //Para que quede centrado verticalmente

    leftPanel.add(reinicio);
    leftPanel.setBackground(VERDE_PANEL_SUPERIOR);
    leftPanel.setPreferredSize(panelBanderillas.getPreferredSize()); //Pilla el mismo tamaño para que sea simetrico

    pausa.setText("||");
    pausa.setOpaque(false);
    pausa.setFocusable(false);
    pausa.setMargin(new Insets(0, 0, 0, 0)); //El boton no tine margenes, ocupa toda la casilla
    pausa.setBorderPainted(false); //Le quito el borde para que no parezca un botón
    pausa.setPreferredSize(new Dimension(45, 40));
    pausa.addActionListener(e -> {
      if (juego.pausar()) {
        panelPrincipal.setVisible(false); //Oculta el tablero
        pausa.setText("▶");
      } 
      else if (juego.despausar()) {
        panelPrincipal.setVisible(true); //Vuelve a hacer visible el tablero
        pausa.setText("||");
      }
    });

    numBanderillas();

    //Inicializo todas las casillas (botones)
    for (int i = 0; i < tamano; i++){
      for (int j = 0; j < tamano; j++){
        final int fila = i, column = j;    //Necesario que sean final para usar el listener
        JButton boton = botones[i][j] = botonTablero();
        boton.setBackground(colorTablero(i, j, VERDE_CLARITO, VERDE_OSCURO)); //Color de las casillas
        boton.addMouseListener(click(fila, column));
        panelPrincipal.add(boton);
      }
    }

    //Añadir todo a la ventana
    ventana.add(panelSuperior, BorderLayout.NORTH);
    ventana.add(contenedor, BorderLayout.CENTER);
    ventana.revalidate();           //Actualiza la ventana
  }

  /**
   * Función auxiliar para crear los botones del tablero de juego
   * @return el {@code JButton} creado con rollOver
   */
  private JButton botonTablero(){
    JButton boton = new JButton() {
      @Override
      public Color getBackground() { //Añade rollOver
        Color color = super.getBackground();
        ButtonModel model = getModel();
        if (color != null && model.isRollover() && !model.isPressed()) {
          if (color.equals(VERDE_CLARITO))  return VERDE_CLARITO_HOVER;
          if (color.equals(VERDE_OSCURO))   return VERDE_OSCURO_HOVER;
          if (color.equals(MARRON_CLARITO)) return MARRON_CLARITO_HOVER;
          if (color.equals(MARRON_OSCURO))  return MARRON_OSCURO_HOVER;
        }
        return color;
      }
    };
    boton.setModel(new ModeloCasilla());
    boton.setFocusable(false); 
    boton.setMargin(new Insets(0, 0, 0, 0)); //El boton no tine margenes, ocupa toda la casilla
    boton.setBorderPainted(false); //Le quito el borde para que no parezca un botón
    boton.setFont(new Font("Dialog", Font.BOLD, 20));
    return boton;
  }

  /**
   * Comprueba si el boton está en un estado clickeable para el botón del ratón pulsado
   * @param e {@code MouseEvent} para saber qué botón del ratón se ha pulsado
   * @param fila ccordenada y
   * @param columna coordenada x
   * @return {@code true} si se puede clickar, {@code false} e.o.c.
   */
  private boolean esClickeable(MouseEvent e, int fila, int columna){
    EstadoCasilla estado = juego.getEstado(fila, columna);
    if (SwingUtilities.isLeftMouseButton(e)){
      return estado == EstadoCasilla.OCULTA;
    }
    if (SwingUtilities.isRightMouseButton(e)){
      return (estado == EstadoCasilla.OCULTA || estado == EstadoCasilla.BANDERILLA) && !juego.getPrimerClick();
    }
    if (SwingUtilities.isMiddleMouseButton(e)){
      return juego.getNum(fila, columna) > 0;
    }
    return false;
  }

  /**
   * Función auxiliar para distinguir entre click derecho, izquierdo o central
   * @param fila coordenada y
   * @param columna coordenada x
   * @return el {@code MouseAdapter} que gestiona las acciones de click del usuario
   */
  private MouseAdapter click (int fila, int columna){
    return new MouseAdapter() {
      @Override
      public void mousePressed(MouseEvent e) { //Se activa cuando se pulsa el boton con el click derecho
        boolean aux = esClickeable(e, fila, columna);
        ((ModeloCasilla) ((JButton) e.getComponent()).getModel()).pulsar(aux);
      }

      @Override
      public void mouseReleased(MouseEvent e) {//Se activa cuando se suelta el boton
        ((ModeloCasilla) ((JButton) e.getComponent()).getModel()).pulsar(false);
        if (e.getComponent().contains(e.getPoint())) { //Comprueba que el click se ha hecho dentro del boton del que se ha iniciado
          if (SwingUtilities.isLeftMouseButton(e)){ 
            manejarClickDesp(fila, columna);
          }
          else if (SwingUtilities.isRightMouseButton(e)){
            manejarClickBanderilla(fila, columna);
          }
          else if (SwingUtilities.isMiddleMouseButton(e)){
            manejarClickCentral(fila, columna);
          }
        }
      }
    };  
  }

  /**
   * Manejo del click en modo despejar casilla
   * @param fila coordenada y
   * @param columna coordenada x
   */
  private void manejarClickDesp(int fila, int columna){
    boolean primerClick = juego.getPrimerClick();
    Jugada jugada = juego.clickDesp(fila, columna);
    if (primerClick){
      iniciarTimer();
    }
    jugadaDespejar(jugada);
  }

  /**
   * Comprueba el resultado y despeja las casillas de la última jugada
   * @param jugada {@link Jugada} a comprobar
   */
  private void jugadaDespejar(Jugada jugada){
    despejarHuecos(jugada.despejadas());
    switch(jugada.resultado()){
      case DERROTA:
        desactivarTablero();
        finPartida(false); break;
      
      case VICTORIA:
        desactivarTablero();
        finPartida(true); break;
      
      default: break;
    }
  }

  /**
   * Manejo del click en modo poner banderilla
   * @param fila coordenada y
   * @param columna coordenada x
   */
  private void manejarClickBanderilla(int fila, int columna){ 
    if(juego.clickBanderilla(fila, columna)) {
      pintarCasilla(fila, columna);
      numBanderillas();
    }
  }

  /**
   * Manejo del click en modo despejar adyacentes
   * @param fila coordenada y
   * @param columna coordenada x
   */
  private void manejarClickCentral(int fila, int columna){
    Jugada jugada = juego.clickCentral(fila, columna);
    jugadaDespejar(jugada);
  }

  /**
   * Asigna un String dependiendo del estado de la casilla
   * @param fila
   * @param columna
   * @return el String de la {@link core.Casilla Casilla}
   */
  private String estadoToStr(int fila, int columna){
    switch(juego.getEstado(fila, columna)){
      case FALLO: return "❌";
      case BANDERILLA: return "🚩";
      case OCULTA: return "";
      case VISIBLE: 
        if (juego.esMina(fila, columna)){
          return "💣";
        }
        int minasVecinas = juego.getNum(fila, columna);
        return (minasVecinas == 0) ? "" : minasVecinas + "";
      default: return null;
    }
  }

  /**
   * Función auxiliar para pintar los botones tras una jugada
   * @param fila coordenada y
   * @param columna coordenada x
   */
  private void pintarCasilla(int fila, int columna) {
    JButton boton = botones[fila][columna];
    String txt = estadoToStr(fila, columna);
    boton.setText(txt);
    boton.setForeground(addColorText(txt));
  }

  /**
   * Despeja la {@link core.Casilla Casilla} (x,y) y le cambia el {@code Color} y el número a su botón
   * @param fila cordenada y
   * @param columna coordenada x
   */
  private void despejarCasilla (int fila, int columna){
    pintarCasilla(fila, columna);
    botones[fila][columna].setBackground(getColor(fila, columna));
    if (juego.getNum(fila, columna) == 0){
      ((ModeloCasilla) botones[fila][columna].getModel()).bloquear();
    }
  }

  /**
   * Desactiva todos los botones del tablero
   */
  private void desactivarTablero() {
    for (JButton[] fila : botones) {
      for (JButton boton : fila) {
        ((ModeloCasilla) boton.getModel()).bloquear();
      }
    }
  }

  /**
   * Recorre la lista de {@link core.Casilla Casilla} modificadas en la jugada
   * @param despejados lista con los {@code Point} del tablero despejados
   */
  private void despejarHuecos(List<Point> despejados) { 
    for(Point punto : despejados){
      despejarCasilla(punto.y, punto.x);            
    }
    numBanderillas();
  }

  /**
   * Da {@code Color} a las casillas despejadas
   * @param fila coordenada y
   * @param columna coordenada x
   * @return {@code Color} de la casilla (x,y)
   */
  private Color getColor (int fila, int columna) { 
    EstadoCasilla estado = juego.getEstado(fila, columna);
    if (juego.esMina(fila, columna) || estado == EstadoCasilla.BANDERILLA || estado == EstadoCasilla.FALLO) {
      return colorTablero(fila, columna, VERDE_CLARITO, VERDE_OSCURO);
    }
    return colorTablero(fila, columna, MARRON_CLARITO, MARRON_OSCURO);
  }

  /**
   * Aclara un color
   * @param c {@code Color} original
   * @param factor entre 0 (igual) y 1 (blanco)
   * @return el {@code Color} aclarado
   */
  private static Color aclarar(Color c, float factor) {
    if (c != null && factor >= 0f && factor <= 1f){
      int r = (int) (c.getRed()   + (255 - c.getRed())   * factor);
      int g = (int) (c.getGreen() + (255 - c.getGreen()) * factor);
      int b = (int) (c.getBlue()  + (255 - c.getBlue())  * factor);
      return new Color(r, g, b);
    }
    return c;
  }

  /**
   * Cambia el color del texto de la casilla segun el número
   * @param num número del botón
   * @return {@code Color} a poner
   */
  private Color addColorText (String num){
    switch (num){
      case "1": return CIAN;
      case "2": return VERDE;
      case "❌": 
      case "🚩":
      case "3": return ROJO;
      case "4": return MORADO;
      case "5": return Color.YELLOW;
      case "6": return AZUL;
      default: return Color.BLACK;
    }
  }

  /**
   * Función auxiliar para dar el patrón a las casillas de tablero de ajedrez
   * @param fila coordenada y
   * @param columna coordenada x
   * @param claro primer {@code Color}
   * @param oscuro segundo {@code Color}
   * @return el {@code Color} que toque dependiendo de su posición (x,y)
   */
  private static Color colorTablero(int fila, int columna, Color claro, Color oscuro) {
    return (fila + columna) % 2 == 0 ? claro : oscuro;
  }

  /**
   * Inicia el cronometro de la partida
   */
  private void iniciarTimer(){
    timer = new Timer(200, e -> labelTimer.setText(Records.toStr(juego.getTiempo())));
    timer.start();
  }

  /**
   * Pone las imagenes que corresponda con el numero de banderillas restantes
   */
  private void numBanderillas(){ 
    int banderillas = juego.getBanderillasRestantes();
    //Primer numero
    imagen1.setIcon(getImageIcon(rutas[banderillas / 10], 50, 50)); 
    //Segundo numero
    imagen2.setIcon(getImageIcon(rutas[banderillas % 10], 50, 50)); 
  }

  /**
   * Devuelve una imagen redimensionada dada la ubiación
   * @param path ruta a la imagen
   * @param width anchura
   * @param height altura
   * @return {@code ImageIcon} si se encuentra la imagen, si no {@code null}
   */
  private ImageIcon getImageIcon(String path, int width, int height) {
    if (path == null) { 
      return null;
    }
    if (cacheImagenes.containsKey(path)) {
      return cacheImagenes.get(path);
    }
    java.net.URL imgURL = BuscaminasGUI.class.getResource(path);
    if (imgURL == null) {
      System.err.println("Couldn't find file: " + path);
      return null;
    }
    ImageIcon original = new ImageIcon(imgURL);
    BufferedImage scaled = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2d = scaled.createGraphics();
    g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
    g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g2d.drawImage(original.getImage(), 0, 0, width, height, null);
    g2d.dispose();

    ImageIcon resultado = new ImageIcon(scaled);
    cacheImagenes.put(path, resultado);
    return resultado;
  }

  /**
   * Crea una mini ventana de fin al terminar la partida
   * @param fin {@code true} si se ha gando la partida, {@code false} si se ha perdido
   */
  private void finPartida(boolean fin) {
    //Se deja de contar los segundos
    timer.stop();

    String msg = (fin) ? "¡Has ganado!" : "Has perdido...";
    JDialog dialog = new JDialog(ventana, "Fin de la partida", true);
    JPanel botonesPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
    JPanel tiempos = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
    JButton reiniciar = new JButton("Reiniciar");
    JButton salir = new JButton("Salir");
    JLabel mensaje = new JLabel(msg, JLabel.CENTER);
    JLabel record = new JLabel("00:00", JLabel.CENTER);
    JLabel tiempo = new JLabel(fin ? labelTimer.getText() : "___", JLabel.CENTER);

    if (fin) { //Caso en el que se ha ganado la partida
      registroRecords.registrarRecord(dificultad, juego.getTiempo()); //Comprueba el nuevo record
    }
    record.setText(Records.toStr(registroRecords.getRecord(dificultad)));

    tiempo.setFont(labelTimer.getFont());
    tiempo.setForeground(Color.BLACK);
    tiempo.setBorder(labelTimer.getBorder());

    record.setFont(new Font("Bauhaus 93", Font.BOLD, 32));
    record.setForeground(Color.BLACK);
    record.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0)); //Para que quede centrado verticalmente

    tiempos.add(tiempo);
    tiempos.add(record);

    mensaje.setFont(new Font("Dialog", Font.BOLD, 18));
    mensaje.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

    reiniciar.setFocusable(false);
    salir.setFocusable(false);
    salir.setPreferredSize(reiniciar.getPreferredSize());

    salir.addActionListener(e -> {dialog.dispose(); ventana.dispose();});
    reiniciar.addActionListener(e -> {dialog.dispose(); reinicio();});
    
    botonesPanel.add(reiniciar);
    botonesPanel.add(salir);
    botonesPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

    dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
    dialog.add(mensaje, BorderLayout.NORTH);
    dialog.add(tiempos, BorderLayout.CENTER);
    dialog.add(botonesPanel, BorderLayout.SOUTH);
    dialog.setSize(300, 200);
    dialog.setLocationRelativeTo(ventana);
    dialog.setResizable(false);
    dialog.setVisible(true);
  }

  /**
   * Reinicia la partida
   */
  private void reinicio() {
    ventana.getContentPane().removeAll(); 
    ventana.getContentPane().setBackground(null);
    inicializar(dificultad);
  }
  
  /**
   * Modelo de botón que deja de reaccionar cuando está bloqueado
   */
  private static class ModeloCasilla extends DefaultButtonModel { //OBS: constructor por defecto de java (llama a super())
    private boolean bloqueado = false;

    /**
     * Bloquea, desactivando tanto el rollover como el armed y el pressed e impide cambiarlo de vuelta
     */
    protected void bloquear() {
      setRollover(false);
      pulsar(false);
      bloqueado = true;
    }

    /**
     * Quita o pone el armed y el pressed
     * @param activar
     */
    public void pulsar(boolean activar){
      setArmed(activar);
      setPressed(activar);
    }

    // El rollover es cuando el ratón está encima del botón
    @Override public void setRollover(boolean b) { 
      if (!bloqueado) {
        super.setRollover(b); 
      }
    } 

    // El armado permite que se active la action del botón
    @Override public void setArmed(boolean b) { 
      if (!bloqueado) {
        super.setArmed(b); 
      }
    }

    // El presionado cambia visualmente el botón para que pareza que está siendo presionado
    @Override public void setPressed(boolean b)  { 
      if (!bloqueado) {
        super.setPressed(b); 
      }
    }
  }
}