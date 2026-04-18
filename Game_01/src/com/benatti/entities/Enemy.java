package com.benatti.entities;

import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.Random;

import com.benatti.main.Game;
import com.benatti.main.Sound;
import com.benatti.world.AStar;
import com.benatti.world.Camera;
import com.benatti.world.Vector2i;

public class Enemy extends Entities{
	
	private double speed = 0.4;
	

	protected int frames = 0, maxFrames = 20, index = 0, maxIndex = 1;
	private BufferedImage[] sprites; 
	private int life = 10;
	
	private boolean isDamage = false;
	private int damageFamaes =10, damageCurrent = 0;
	
	public static boolean comecou = false;
	

	public Enemy(int x, int y, int width, int height, BufferedImage sprite) {
		super(x, y, width, height, null);
		sprites = new BufferedImage[2];
		sprites[0] = Game.spritesheet.getSprite(112, 16, 16, 16);
		sprites[1] = Game.spritesheet.getSprite(112+16, 16, 16, 16);
	}
	
	public void tick() {
		/*if(Game.rand.nextInt(100) < 30) {*///Metodo mais simples quando tem muitas entidades, para nao travar faz assim
		//A colisao dos enemigos q vai fazer vai ser o quando o jogo é mais simples, mas agr q estou no modulo mais avançado vou fazer da forma mais complexa
		/*if(this.calculateDistance(this.getX(), this.getY(), Game.player.getX(), Game.player.getY()) < 100) {//Os inimigos so vao atras do player quando a diferenca de pixels é o valor informado
			if(this.isColiddingWithPlayer() == false) {
				if((int)x < Game.player.getX() && World.isFree((int)(x+speed), this.getY())
						&& !isColidding((int)(x+speed), this.getY())) {
					x+=speed;
				}else if((int)x > Game.player.getX() && World.isFree((int)(x-speed), this.getY())
						&& !isColidding((int)(x-speed), this.getY())) {
					x-=speed;
				}
				if((int)y < Game.player.getY() && World.isFree(this.getX(), (int)(y+speed))
						&& !isColidding(this.getX(), (int)(y+speed))) {
					y+=speed;
				}else if((int)y > Game.player.getY() && World.isFree(this.getX(), (int)(y-speed))
						&& !isColidding(this.getX(), (int)(y-speed))) {
					y-=speed;
				}
			}
			else {
				//Estamos perto do player
				if(Game.rand.nextInt(100) < 10) {
					//Sound.hurtEffect.play();
					Game.player.life-= Game.rand.nextInt(3);
					Game.player.isDamage = true;
				}
			}
		}
		else {
			
		}*/
		depth = 1;
		maskx = 7;masky = 7; mwidth = 11; mheight = 12;	
		if(!isColiddingWithPlayer()) {
			if(path == null || path.size() == 0) {
				Vector2i start = new Vector2i((int)(x/16), (int)(y/16));
				Vector2i end = new Vector2i((int)(Game.player.x/16), (int)(Game.player.y/16));
				path = AStar.findPath(Game.world, start, end);
			}
		}else {
			if(new Random().nextInt(100) < 5) {
				//Sound.hurtEffect.play();
				//Sound.hurt.play();
				Game.player.life--;//Game.rand.nextInt(3);
				Game.player.isDamage = true;
			}
		}
		if(/*Game.npc.show*/ comecou) {
			if(new Random().nextInt(100)<50)
				followPath(path);
			if(new Random().nextInt(100) < 5) {
				Vector2i start = new Vector2i((int)(x/16), (int)(y/16));
				Vector2i end = new Vector2i((int)(Game.player.x/16), (int)(Game.player.y/16));
				path = AStar.findPath(Game.world, start, end);
			}
		}
		
		frames++;
		if(frames == maxFrames) {
			frames = 0;
			index++;
			if(index > maxIndex) {
				index = 0;
			}
		}
		
		collidingBullets();
		
		if(life <= 0) {
			destroiSelf();
			return;
		}
		
		if(isDamage) {
			this.damageCurrent++;
			if(this.damageCurrent == this.damageFamaes) {
				this.damageCurrent = 0;
				this.isDamage = false;
			}
		}
	}
	
	public void destroiSelf() {
		Game.entities.remove(this);//So ta removendo da lista entities
		Game.enemies.remove(this);//Para funcionar a troca de mapa, tem q tirar da lista q ta usando de comparação q é enimies
	}
	
	public void collidingBullets() {
		for (int i = 0; i < Game.bullets.size(); i++) {
			Entities e = Game.bullets.get(i);
			if (e instanceof BulletShoot) {
				if(Entities.isColidding(this, e)) {
					isDamage = true;
					life--;
					Game.bullets.remove(i);
					return;
				}
			}
		}
	}
	
	public boolean isColiddingWithPlayer() {
		
		Rectangle enemyCurrent = new Rectangle(this.getX()+maskx, this.getY()+masky, mwidth,mheight);
		Rectangle player = new Rectangle(Game.player.getX(),Game.player.getY(),16,16);
		
		
		return enemyCurrent.intersects(player);
	}
	
	
	
	
	public void render(Graphics g) {
		if(!isDamage) {
			g.drawImage(sprites[index], this.getX()-Camera.x, this.getY()-Camera.y, null);
		}else {
			g.drawImage(Entities.ENEMY_FEEDBACK, this.getX()-Camera.x, this.getY()-Camera.y, null);
			
		}
		//g.setColor(Color.blue);
		//g.fillRect(this.getX()+maskx-Camera.x, this.getY()+masky-Camera.y, mwidth, mheight);
	}
}
