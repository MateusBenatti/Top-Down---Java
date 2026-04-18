package com.benatti.world;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.IOException;
import java.util.ArrayList;

import javax.imageio.ImageIO;

import com.benatti.entities.Bullet;
import com.benatti.entities.Enemy;
import com.benatti.entities.Entities;
import com.benatti.entities.Flor;
import com.benatti.entities.LifePack;
import com.benatti.entities.Particle;
import com.benatti.entities.Player;
import com.benatti.entities.Weapon;
import com.benatti.graficos.Spritesheet;
import com.benatti.main.Game;

public class World {
	
	public static Tile[] tiles;
	public static int HEIGHT,WIDTH;
	public static final int TILE_SIZE = 16;
	

	public World(String path) {
		//CRIAR MAPAS AUTOMATICAMENTE
		/*Game.player.setX(0);
		Game.player.setY(0);
		WIDTH = 100;
		HEIGHT = 100;
		tiles = new Tile[WIDTH * HEIGHT];
		
		for(int xx = 0; xx < WIDTH;xx++) {
			for(int yy = 0; yy < HEIGHT;yy++) {
				tiles[xx+(yy*WIDTH)] = new WallTile(xx*16,yy*16, Tile.TILE_WALL2);
			}
		}
		
		int dir = 0;
		int xx = 0, yy = 0;*/
		
		/*for (int i = 0; i < 200*//*Define o tamanho do mapa criado*//*; i++) {
			tiles[xx+(yy*WIDTH)] = new FloorTile(xx*16,yy*16, Tile.TILE_FLOOR);
			if(dir ==0) {
				//Direita
				//tiles[xx+(yy*WIDTH)] = new Tile(xx*16,yy*16, Tile.TILE_FLOOR);
				if(xx < WIDTH) {
					xx++;
				}
			}else if (dir == 1) {
				//Esquerda
				if(xx > 0) {
					xx--;
				}
			}else if (dir == 2) {
				//Baixo
				if(yy < HEIGHT) {
					yy++;
				}
			}else if (dir == 3) {
				//Cima
				if(yy > 0) {
					yy--;
				}
			}
			if(Game.rand.nextInt(100) < 30) {
				dir = Game.rand.nextInt(4);
			}

			tiles[xx+(yy*WIDTH)] = new FloorTile(xx*16,yy*16, Tile.TILE_FLOOR);
		}*/
		//RENDENIZAR MAPA CRIADO
		try {//Todo esse try é para pegar a cor dos pixels no mapa e transformar nos sprites
			BufferedImage map = ImageIO.read(getClass().getResource(path));
			int[] pixels = new int[map.getWidth()*map.getHeight()];
			WIDTH = map.getWidth();
			HEIGHT = map.getHeight();
			tiles = new Tile[map.getWidth()*map.getHeight()];
			map.getRGB(0, 0, map.getWidth(),map.getHeight(),pixels,0,map.getWidth());
			
			for(int xx = 0; xx < map.getWidth(); xx++) {
				for(int yy = 0; yy < map.getHeight(); yy++) {
					int pixelAtual = pixels[xx + (yy*map.getWidth())];
					if(Game.CUR_LEVEL == 2) {//Esse antes dos pixels serve para os sprites
						//q tem fundo transparente fique algo no fundo deles
						tiles[xx + (yy*WIDTH)] = new FloorTile(xx*16,yy*16,Tile.TILE_FLOOR2);
					}else {
						tiles[xx + (yy*WIDTH)] = new FloorTile(xx*16,yy*16,Tile.TILE_FLOOR);
					}
					if(pixelAtual == 0xFF000000) {
						//Chão
						if(Game.CUR_LEVEL == 2) {
							tiles[xx + (yy*WIDTH)] = new FloorTile(xx*16,yy*16,Tile.TILE_FLOOR2);
						}else {
							tiles[xx + (yy*WIDTH)] = new FloorTile(xx*16,yy*16,Tile.TILE_FLOOR);
						}
					}else if(pixelAtual == 0xFFFFFFFF) {
						//Parede
						tiles[xx + (yy*WIDTH)] = new WallTile(xx*16,yy*16,Tile.TILE_WALL);
					}else if(pixelAtual == 0xFF4800FF) {
						//Player
						Game.player.setX(xx*16);
						Game.player.setY(yy*16);
					}else if(pixelAtual == 0xFFFF0000) {
						//Inimigo
						Enemy en = new Enemy(xx*16,yy*16,16,16,Entities.ENEMY_ENT);
						Game.entities.add(en);
						Game.enemies.add(en);
					}else if(pixelAtual == 0xFFFF6A00) {
						//Arma
						Game.entities.add(new Weapon(xx*16,yy*16,16,16,Entities.WEAPON_ENT));
					}else if (pixelAtual == 0xFFFF7F7F) {
						//life Pack
						LifePack pack = new LifePack(xx*16,yy*16,16,16,Entities.LIFEPACK_ENT);
						Game.entities.add(pack);
					}else if(pixelAtual == 0xFFFFD800) {
						//Munição
						Game.entities.add(new Bullet(xx*16,yy*16,16,16,Entities.BULLET_ENT));
					}else if(pixelAtual == 0xFF00FF21) {
						tiles[xx + (yy*WIDTH)] = new FloorTile(xx*16,yy*16,Entities.FLOWER);
						
					}else if (pixelAtual == 0xFF007F0E) {
						Flor arbusto = new Flor(xx*16,yy*16,16,16,Entities.ARBUSTO);
						Game.entities.add(arbusto);
					}
		
				}
			/*if(pixels[i] == 0xFFFF0000)*///Se colocar o 0x vai pegar em hexadecimal a cor q é pra mudar por qual sprite
			//Precisa colocar dois FF no inicio da cor por causa da opacidade
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	public static void generateParticles(int amount, int x, int y) {//cria particulas de efeitos
		for(int i = 0; i < amount;i++) {
			Game.entities.add(new Particle(x,y,1,1,null));
		}
	}
	
	public static boolean isFreeDynamic(int xnext, int ynext, int width, int height) {
		int x1 = xnext/ TILE_SIZE;
		int y1 = ynext/ TILE_SIZE;
		
		int x2 = (xnext + width-1) / TILE_SIZE;
		int y2 = ynext/ TILE_SIZE;
		
		int x3 = xnext/ TILE_SIZE;
		int y3 = (ynext + height-1) / TILE_SIZE;
		
		int x4 = (xnext + width-1)/ TILE_SIZE;
		int y4 = (ynext + height-1)/ TILE_SIZE;
		
		if(!((tiles[x1 + (y1*World.WIDTH)] instanceof WallTile) || 
				(tiles[x2 + (y2*World.WIDTH)] instanceof WallTile) ||
				(tiles[x3 + (y3*World.WIDTH)] instanceof WallTile) ||
				(tiles[x4 + (y4*World.WIDTH)] instanceof WallTile))) {
			return true;
		}if(Game.player.z>0) {
			return true;
		}
		return false;
	}
	
	public static boolean isFree(int xnext, int ynext) {
		int x1 = xnext/ TILE_SIZE;
		int y1 = ynext/ TILE_SIZE;
		
		int x2 = (xnext + TILE_SIZE-1) / TILE_SIZE;
		int y2 = ynext/ TILE_SIZE;
		
		int x3 = xnext/ TILE_SIZE;
		int y3 = (ynext + TILE_SIZE-1) / TILE_SIZE;
		
		int x4 = (xnext + TILE_SIZE-1)/ TILE_SIZE;
		int y4 = (ynext + TILE_SIZE-1)/ TILE_SIZE;
		
		if(!((tiles[x1 + (y1*World.WIDTH)] instanceof WallTile) || 
				(tiles[x2 + (y2*World.WIDTH)] instanceof WallTile) ||
				(tiles[x3 + (y3*World.WIDTH)] instanceof WallTile) ||
				(tiles[x4 + (y4*World.WIDTH)] instanceof WallTile))) {
			return true;
		}if(Game.player.z>0) {
			return true;
		}
		return false;
	}
	
	public static void restarGame(String level) {
		Game.entities.clear();
		Game.enemies.clear();
		Game.bullets.clear();
		Game.entities = new ArrayList<Entities>();
		Game.enemies = new ArrayList<Enemy>();
		Game.spritesheet = new Spritesheet("/spritesheet.png");
		Game.player = new Player(0,0,16,16,Game.spritesheet.getSprite(32, 0, 16, 16));
		Game.entities.add(Game.player);//adicionar o player nas funçoes das entidades
		Game.world = new World("/"+level);
		Game.minimapa = new BufferedImage(World.WIDTH, World.HEIGHT, BufferedImage.TYPE_INT_RGB);
		Game.minimapaPixels = ((DataBufferInt)Game.minimapa.getRaster().getDataBuffer()).getData();
		//Sound.music.loop();
		
		return;
	}
	
	public void render(Graphics g) {
		int xstart = Camera.x >> 4;//mesma coisa q dividir por 16, so q muito mais rapido
		int ystart = Camera.y >> 4;
		
		int xfinal = xstart + (Game.WIDTH >> 4);
		int yfinal = ystart + (Game.HEIGHT >> 4);
		
		for(int xx = xstart; xx <= xfinal;xx++) {
			for(int yy = ystart; yy <= yfinal;yy++) {
				if(xx < 0 || yy < 0 || xx >= WIDTH || yy >= HEIGHT )//o arrei do Tile pode ser negativo e dar um erro, entao precisa desse if
					continue;
				Tile tile = tiles[xx + (yy*WIDTH)];
				tile.render(g);
			}
		}
	}
	
	public static void renderMiniMapa() {
		for(int i = 0;i < Game.minimapaPixels.length; i++) {
			Game.minimapaPixels[i] = 0;
		}
		for(int xx = 0; xx < WIDTH;xx++) {
			for(int yy = 0; yy < HEIGHT;yy++) {
				if(tiles[xx + (yy*WIDTH)] instanceof WallTile) {
					Game.minimapaPixels[xx + (yy*WIDTH)] = 0xff0000;
				}
			}
		}
		
		int xPlayer = Game.player.getX()/16;
		int yPlayer = Game.player.getY()/16;
		
		Game.minimapaPixels[xPlayer + (yPlayer*WIDTH)] = 0x0000ff;
	}
	
}
