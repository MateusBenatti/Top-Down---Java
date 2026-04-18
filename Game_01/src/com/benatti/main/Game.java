package com.benatti.main;

import java.awt.Canvas;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.image.BufferStrategy;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import javax.imageio.ImageIO;
import javax.swing.JFrame;

import com.benatti.entities.BulletShoot;
import com.benatti.entities.Enemy;
import com.benatti.entities.Entities;
import com.benatti.entities.Npc;
import com.benatti.entities.Player;
import com.benatti.graficos.Spritesheet;
import com.benatti.graficos.UI;
import com.benatti.world.World;

public class Game extends Canvas implements Runnable,KeyListener, MouseListener, MouseMotionListener{
	
	private static final long serialVersionUID = 1L;
	public static JFrame frame;
	private Thread thread;
	private boolean isRunning = true;
	public static final int WIDTH = 240;
	public static final int HEIGHT = 160;
	public static final int SCALE = 3;
	
	public static int CUR_LEVEL = 1,MAX_LEVEL = 3;
	private BufferedImage image;
	 
	public static List<Entities> entities;
	public static List<Enemy> enemies;
	public static List<BulletShoot> bullets;
	public static Spritesheet spritesheet;
	
	public static Player player;
	
	public static World world;
	
	public static Random rand;
	
	public UI ui;
	
	//Importar Fonte
	public InputStream stream = ClassLoader.getSystemClassLoader().getResourceAsStream("pixelfont.ttf");
	public InputStream stream2 = ClassLoader.getSystemClassLoader().getResourceAsStream("pixelfont2.ttf");
	public InputStream stream3 = ClassLoader.getSystemClassLoader().getResourceAsStream("pixelfont3.ttf");
	public InputStream stream4 = ClassLoader.getSystemClassLoader().getResourceAsStream("pixelfont.ttf");
	public static Font font1,font2,font3, font4;
	
	public static String gameState = "MENU";//Fazendo game Over
	private boolean showMessangeGameOver = true;
	private int framesGameOver = 0;
	private boolean restartGame = false;
	
	//Sistema de cutscene!
	public static int entrada = 1, comecar = 2;
	public static int jogando = 3;
	public static int estado_cena = entrada;
	public int timeCena = 0, maxTimeCena = 60*3/*3segundos*/;
	public boolean showMessageCutscene = false;
	
	public Menu menu;
	public int[] pixels;
	public BufferedImage lightmap;
	public static int[] lightMapPixels;
	public static int[] minimapaPixels;
	
	public static BufferedImage minimapa;
	
	public boolean saveGame = false;
	public static int mx;
	public static int my;
	
	public static Npc npc;
	
	public Game() {
		//Sound.musicBackground.loop();//Faz a musica de fundo ficar tocando num loop
		rand = new Random();
		addKeyListener(this);
		addMouseListener(this);
		addMouseMotionListener(this);
		//COLOCAR FULL SCREEM
		//setPreferredSize(new Dimension(Toolkit.getDefaultToolkit().getScreenSize()));
		
		setPreferredSize(new Dimension(WIDTH*SCALE,HEIGHT*SCALE)); 
		initFrame();
		//Inicializando objetos
		
		ui = new UI();
		image = new BufferedImage(WIDTH,HEIGHT,BufferedImage.TYPE_INT_RGB);
		try {
			lightmap = ImageIO.read(getClass().getResource("/lightmap.png"));
		} catch (IOException e1) {
			e1.printStackTrace();
		}
		lightMapPixels = new int[lightmap.getWidth()*lightmap.getHeight()];
		lightmap.getRGB(0, 0, lightmap.getWidth(), lightmap.getHeight(), lightMapPixels, 0, lightmap.getWidth());
		pixels = ((DataBufferInt)image.getRaster().getDataBuffer()).getData();
		entities = new ArrayList<Entities>();
		enemies = new ArrayList<Enemy>();
		bullets = new ArrayList<BulletShoot>();
		
		spritesheet = new Spritesheet("/spritesheet.png");
		player = new Player(0,0,16,16,spritesheet.getSprite(32, 0, 16, 16));
		entities.add(player);//adicionar o player nas funçoes das entidades
		world = new World("/level1.png");
		
		
		
		minimapa = new BufferedImage(World.WIDTH, World.HEIGHT, BufferedImage.TYPE_INT_RGB);
		minimapaPixels = ((DataBufferInt)minimapa.getRaster().getDataBuffer()).getData();
		
		try {//Criando a fonte e definindo o tamanho
			font1 = Font.createFont(Font.TRUETYPE_FONT, stream).deriveFont(45f);
			font2 = Font.createFont(Font.TRUETYPE_FONT, stream2).deriveFont(12f);
			font3 = Font.createFont(Font.TRUETYPE_FONT, stream3).deriveFont(50f);
			font4 = Font.createFont(Font.TRUETYPE_FONT, stream4).deriveFont(15f);
			
		} catch (FontFormatException | IOException e) {
			e.printStackTrace();
		}
		npc = new Npc(100,80,16,16,spritesheet.getSprite(32, 64, 16, 16));
		entities.add(npc);
		menu = new Menu();
		
	}
	
	public void initFrame() {
		frame = new JFrame("Game #1");
		frame.add(this);
		//ARRUMAR ALGUMAS CONFIGURAÇÕES PARA FICAR EM TELA CHEIA
		//frame.setUndecorated(true);//tira a opção da barra de minimizar, aumentar tela, etc
		
		frame.setResizable(false);
		frame.pack();
		//TROCAR Icone da Janela
		Image imagem = null;
		try {
			imagem = ImageIO.read(getClass().getResource("/icone.png"));
		} catch (IOException e) {
			e.printStackTrace();
		}
		frame.setIconImage(imagem);//fazer a imagem do icone aparecer
		
		//TROCAR Cursor
		Toolkit toolkit = Toolkit.getDefaultToolkit();
		Image image = toolkit.getImage(getClass().getResource("/cursor.png"));
		Cursor c = toolkit.createCustomCursor(image, new Point(0,0),"img");
		frame.setCursor(c);
		
		frame.setAlwaysOnTop(true);
		frame.setLocationRelativeTo(null);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setVisible(true);
	}
	
	public synchronized void start() {
		thread = new Thread(this);
		isRunning = true;
		thread.start();
	}
	
	public synchronized void stop() {
		isRunning = false;
		try {
			thread.join();
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
		
	}
	
	public static void main(String args[]) {
		Game game = new Game();
		game.start();
	}
	
	public void tick() {
		if(gameState == "Normal") {
			if(Game.estado_cena == jogando) {//Saio da cutscen
				if(this.saveGame) {
					this.saveGame = false;
					String[] opt1 = {"level","vida"};
					int[] opt2 = {this.CUR_LEVEL,(int) player.life};
					Menu.saveGame(opt1,opt2, 10);
					System.out.println("Jogo Salvo!");
				}
				this.restartGame = false;
				for(int i = 0; i < entities.size();i++) {
					Entities e = entities.get(i);
					e.tick();
				}
				
				for(int i = 0; i < bullets.size();i++) {
					bullets.get(i).tick();
				}
			}else {//Fazendo a Cutscene
				if(Game.estado_cena == entrada) {//Manipula posição
					if(player.getX() < 150) {
						player.x++;
					}else if(player.getY() > 50) {
						player.y--;
					}else {
						//System.out.println("Game entrada funcionando");
						Game.estado_cena = Game.comecar;
					}
				}else if(Game.estado_cena == comecar) {//Manipula tempo
					//System.out.println("Começando");
					timeCena++;
					if(timeCena == maxTimeCena) {
						Game.estado_cena = jogando;	
					}
				}
			}
			
			if(enemies.size() == 0) {//Ver se todos os inimigos morreram para trocar de fase
				//Avançar para o proximo level
				CUR_LEVEL++;
				if(CUR_LEVEL > MAX_LEVEL) {
					CUR_LEVEL = 1;
				}
				String newWorld = "level"+CUR_LEVEL+".png";
				World.restarGame(newWorld);
			}
		}else if(gameState == "GAME_OVER") {
			this.framesGameOver++;
			if(this.framesGameOver == 35) {
				this.framesGameOver = 0;
				if(this.showMessangeGameOver) {
					this.showMessangeGameOver = false;
				}else{
					this.showMessangeGameOver = true;
				}
			}
			if(restartGame) {
				this.restartGame = false;
				this.gameState = "Normal";
				CUR_LEVEL = 1;
				String newWorld = "level"+CUR_LEVEL+".png";
				World.restarGame(newWorld);
			}
		}else if(gameState == "MENU") {
			//Menu do jogo
			player.updateCamera();//Fazer oplayer aparecer na tela quando o mapa for grande 
			menu.tick();
		}
	}
	/*
	public void drawRectangleExample(int xoff,int yoff){
		for(int xx = 0; xx < 32; xx++) {
			for(int yy = 0; yy < 32; yy++) {
				int xOff = xx + xoff;
				int yOff = yy + yoff;
				if(xOff < 0 || yOff < 0 || xOff >= WIDTH || yOff >= HEIGHT)
					continue;
				pixels[xOff+(yOff*WIDTH)] = 0xff0000;//Transforma um array simples num multidimensional
			}
		}
	}*/
	public void apllyLight() {
		for(int xx = 0;xx < Game.WIDTH; xx++) {
			for(int yy = 0; yy < Game.HEIGHT; yy++) {
				if(lightMapPixels[xx +(yy *Game.WIDTH)] == 0xffffffff ) {
					int pixel = Pixel.getLightBlend(pixels[xx +(yy*Game.WIDTH)], 0x808080/*Luz*/, 0);
					pixels[xx +(yy*Game.WIDTH)] = pixel;
				}
			}
		}
	}
	
	public void render() {
		BufferStrategy bs = this.getBufferStrategy();
		if(bs == null) {
			this.createBufferStrategy(3);
			return;
		}
		Graphics g = image.getGraphics();
		g.setColor(new Color(19,19,19));
		g.fillRect(0,0,WIDTH, HEIGHT);
		
		
		/*Rendenização do Jogo*/
		//Graphics2D g2 = (Graphics2D) g;
		world.render(g);
		Collections.sort(entities,Entities.nodeSorter);
		for(int i = 0; i < entities.size();i++) {
			Entities e = entities.get(i);
			e.render(g);
		}
		for(int i = 0; i < bullets.size();i++) {
			bullets.get(i).render(g);
		}
		
		apllyLight();
		ui.render(g);
		
		g.dispose();
		g = bs.getDrawGraphics();
		//COLOCANDO EM TELA CHEIA O MAPA 
		//g.drawImage(image, 0, 0, Toolkit.getDefaultToolkit().getScreenSize().width, Toolkit.getDefaultToolkit().getScreenSize().height, null);
		
		g.drawImage(image, 0, 0, WIDTH*SCALE, HEIGHT*SCALE, null);
		
		//g.setFont(new Font("arial",Font.BOLD,18));
		g.setFont(font1);
		g.setColor(Color.white);
		g.drawString("Munição: "+ player.municao, 560, 33);
		
		//MINIMAPA
		World.renderMiniMapa();
		g.drawImage(minimapa,24,50,130,130,null);
		//g.drawImage(minimapa,24,50,World.WIDTH*5,World.HEIGHT*5,null);
		
		
		if(gameState == "GAME_OVER") {
			Graphics2D g2 = (Graphics2D)g;//Para deixar o fundo sombreado
			g2.setColor(new Color(0,0,0,100));
			g2.fillRect(0, 0, WIDTH*SCALE, HEIGHT*SCALE);
			//g.setFont(new Font("arial",Font.BOLD,40));
			g.setFont(font3);
			g.setColor(Color.black);
			g.drawString("Game Over!", (WIDTH*SCALE) / 2-203, (HEIGHT*SCALE)/2-30);
			//g.setFont(new Font("arial",Font.BOLD,25));
			g.setFont(font1);
			if(showMessangeGameOver)
				g.drawString(">Pressione Enter para reinicializar<", (WIDTH*SCALE) / 2-210, (HEIGHT*SCALE)/2+30);
		}else if(gameState == "MENU") {
			menu.render(g);
		}
		//rotação do mouse
		/*Graphics2D g2 = (Graphics2D)g;
		double angleMouse = Math.atan2(200+25-my, 200+25-mx);
		g2.rotate(angleMouse,200+25,200+25);//para rotacionar no meio do objeto tem q somar a metade do x e y dele
		g.setColor(Color.red);
		g.fillRect(200, 200, 50, 50);
		*/
		
		//MENSAGE CUTSCENE
		if(Game.estado_cena == Game.comecar) {
			g.setFont(font1);
			g.setColor(Color.white);
			g.drawString(">Esta Preparado para começar???<", (WIDTH*SCALE) / 2-210, (HEIGHT*SCALE)/2+30);
		}
		
		bs.show();
	}
	
	public void run() {
		long lastTime = System.nanoTime();
		double amountOfTicks = 60.0;
		double ns = 1000000000 / amountOfTicks;
		double delta = 0;
		int frames = 0;
		double timer = System.currentTimeMillis();
		requestFocus();//Faz nao precisar clicar na tela para poder executar as funções do teclado
		while(isRunning) {
			long now = System.nanoTime();
			delta+= (now - lastTime)/ns;
			lastTime = now;
			
			if(delta>=1) {
				tick();
				render();
				frames++;
				delta--;
			}
			
			if(System.currentTimeMillis() - timer >= 1000) {
				System.out.println("FPS: "+ frames);
				frames = 0;
				timer+=1000;
			}
		}
		
		stop();
	}

	@Override
	public void keyTyped(KeyEvent e) {
		
		
	}

	public void keyPressed(KeyEvent e) {
		if(e.getKeyCode() == KeyEvent.VK_Z) {
			player.jump = true;
		}
		if(e.getKeyCode() == KeyEvent.VK_RIGHT || e.getKeyCode() == KeyEvent.VK_D) {
			player.right = true;
		}else if(e.getKeyCode() == KeyEvent.VK_LEFT || e.getKeyCode() == KeyEvent.VK_A) {
			player.left = true;
		}
		
		if(e.getKeyCode() == KeyEvent.VK_UP || e.getKeyCode() == KeyEvent.VK_W) {
			player.up = true;
			if(gameState == "MENU") {
				menu.up = true;
			}
		}else if (e.getKeyCode() == KeyEvent.VK_DOWN || e.getKeyCode() == KeyEvent.VK_S) {
			player.down = true;
			if(gameState == "MENU") {
				menu.down = true;
			}
		}
		
		if(e.getKeyCode() == KeyEvent.VK_X) {
			player.shoot = true;
		}
		if(e.getKeyCode() == KeyEvent.VK_ENTER) {
			this.restartGame = true;
			npc.showMessage = false;
			
			if(npc.show) {
				Enemy.comecou = true;
			}

			if(gameState == "MENU") {
				menu.enter = true;
			}
		}
		if(e.getKeyCode() == KeyEvent.VK_ESCAPE) {
			gameState = "MENU";
			menu.pause = true;
		}
		if(e.getKeyCode() == KeyEvent.VK_SPACE) {
			if(gameState == "Normal")
				this.saveGame = true;
		}
	}

	public void keyReleased(KeyEvent e) {
		if(e.getKeyCode() == KeyEvent.VK_RIGHT || e.getKeyCode() == KeyEvent.VK_D) {
			player.right = false;
		}else if(e.getKeyCode() == KeyEvent.VK_LEFT || e.getKeyCode() == KeyEvent.VK_A) {
			player.left = false;
		}
		
		if(e.getKeyCode() == KeyEvent.VK_UP || e.getKeyCode() == KeyEvent.VK_W) {
			player.up = false;
		}else if (e.getKeyCode() == KeyEvent.VK_DOWN || e.getKeyCode() == KeyEvent.VK_S) {
			player.down = false;
		}
		if(e.getKeyCode() == KeyEvent.VK_X) {
			player.shoot = false;
		}
		
	}

	
	public void mouseClicked(MouseEvent e) {
		
	}

	
	public void mousePressed(MouseEvent e) {
		player.mouseShoot = true;
		player.mx = (e.getX()/3);
		player.my = (e.getY()/3);
	}

	
	public void mouseReleased(MouseEvent e) {
		
	}

	
	public void mouseEntered(MouseEvent e) {
		
	}

	
	public void mouseExited(MouseEvent e) {
		
	}

	
	public void mouseDragged(MouseEvent e) {
		
	}

	
	public void mouseMoved(MouseEvent e) {
		this.mx = e.getX();
		this.my = e.getY();
	}
}
