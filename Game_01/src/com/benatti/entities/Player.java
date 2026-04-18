package com.benatti.entities;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import com.benatti.main.Game;
import com.benatti.world.Camera;
import com.benatti.world.World;

public class Player extends Entities{

	public boolean right, up, left, down;
	public double speed = 1.6;
	public static int right_dir = 0, left_dir = 1, up_dir = 2, down_dir = 3;
	public static int dir = right_dir;
	
	private int frames = 0, maxFrames = 5, index = 0, maxIndex = 3;
	private boolean moved = false;
	private BufferedImage[] rightPlayer; 
	private BufferedImage[] leftPlayer;
	private BufferedImage[] upPlayer; 
	private BufferedImage[] downPlayer;
	
	private BufferedImage playerDamage;
	private BufferedImage gunRightDamage;
	private BufferedImage gunLeftDamage;
	
	public double life = 100, maxLife = 100;
	
	public boolean arma = false;
	
	public int municao = 0;
	
	public boolean isDamage = false;
	private int damageFrame = 0;
	
	public boolean shoot = false, mouseShoot = false;
	public int mx,my,drx;
	
	public boolean jump = false, isJumping = false, jumpUp = false, jumpDown = false;
	public int z = 0;
	public int jumpFrames = 50, jumpCur = 0, jumpSpd = 2;
	
	
	public Player(int x, int y, int width, int height, BufferedImage sprite) {
		super(x, y, width, height, sprite);
		
		rightPlayer = new BufferedImage[4];
		leftPlayer = new BufferedImage[4];
		upPlayer = new BufferedImage[4];
		downPlayer = new BufferedImage[4];
		playerDamage = Game.spritesheet.getSprite(0, 16, 16, 16);
		gunRightDamage = Game.spritesheet.getSprite(0, 32, 16, 16);
		gunLeftDamage = Game.spritesheet.getSprite(16, 32, 16, 16);
		for(int i = 0;i<4;i++) {
			rightPlayer[i] = Game.spritesheet.getSprite(32+(i*16), 0, 16, 16);
			leftPlayer[i] = Game.spritesheet.getSprite(80-(i*16), 16, 16, 16);
			upPlayer[i] = Game.spritesheet.getSprite(32+(i*16), 48, 16, 16);
			downPlayer[i] = Game.spritesheet.getSprite(32+(i*16), 32, 16, 16);
		}
		
	}
	
	//FAZENDO FOG OF WAR (QUANDO O PLAYER ANDA VAI RENDENIZANDO MAPA)
	/*public void revealMap() {
		int xx = (int)(x/16);
		int yy = (int)(y/16);
		
		World.tiles[(xx-1)+yy*World.WIDTH].show = true;
		World.tiles[xx+yy*World.WIDTH].show = true;
		World.tiles[(xx+1)+yy*World.WIDTH].show = true;
		
		World.tiles[xx+(yy+1)*World.WIDTH].show = true;
		World.tiles[xx+(yy-1)*World.WIDTH].show = true;
		
		World.tiles[xx-1+(yy-1)*World.WIDTH].show = true;
		World.tiles[xx+1+(yy-1)*World.WIDTH].show = true;
		
		World.tiles[xx-1+(yy+1)*World.WIDTH].show = true;
		World.tiles[xx+1+(yy+1)*World.WIDTH].show = true;
		
	}*/
	
	public void tick() {
		
		//revealMap();
		
		depth = 2;
		if(jump) {//Fake Jump em jogo 2d
			jump = false;
			if(isJumping == false) {
				jump = false;
				isJumping = true;
				jumpUp = true;
			}
		}
		if(isJumping == true) {
			if(jumpUp) {
				jumpCur+=jumpSpd;
			}else if(jumpDown) {
				jumpCur-=jumpSpd;
				if(jumpCur <= 0) {
					isJumping = false;
					jumpDown = false;
					jumpUp = false;
				}
			}
			z = jumpCur;
			if( jumpCur >=jumpFrames) {
				jumpUp = false;
				jumpDown = true;
			}
		}
		moved = false;
		if(right && World.isFree((int)(x+speed),this.getY())) {
			moved = true;
			dir = right_dir;
			x+=speed;
		}else if(left && World.isFree((int)(x-speed),this.getY())) {
			moved = true;
			dir = left_dir;
			x-=speed;
		}
		if(up && World.isFree(this.getX(),(int)(y-speed))) {
			moved = true;
			dir = up_dir;
			y-=speed;
		}else if(down && World.isFree(this.getX(),(int)(y+speed))) {
			dir = down_dir;
			moved = true;
			y+=speed;
		}
		if (moved) {
			frames++;
			if(frames == maxFrames) {
				frames = 0;
				index++;
				if(index > maxIndex) {
					index = 0;
				}
			}
		}
		
		checkCollidionGun();
		checkCollidionAmmo();
		checkCollisionLifePack();
		
		if(isDamage) {
			this.damageFrame++;
			if(this.damageFrame == 8) {
				this.damageFrame = 0;
				isDamage = false;
			}
		}
		
		if(shoot && arma && municao > 0) {
			//Criar bala e atirar
			municao--;
			shoot = false;
			int dx = 0, px =0, py = 6;
			if(dir == right_dir) {
				px = 19;
				dx = 1;
				drx = 1;
			}else if(dir == up_dir) {
				px = 19;
				dx = 1;
				drx = 1;
			}else if(dir == down_dir) {
				px = 19;
				dx = 1;
				drx = 1;
			}else{
				px = -10;
				dx = -1;
				drx = -1;
			}
			
			BulletShoot shoot = new BulletShoot(this.getX()+px,this.getY()+py,3, 3, null, dx, 0);
			Game.bullets.add(shoot);
		}
		if(mouseShoot) {/*Esse é outro metodo q podia ter feito no tiro pela tecla, porem eu adicionei no key release, por isso nao fiz no de cima, mas dava pra fazer dessa forma*/
			mouseShoot = false;
			
			if(arma && municao >0) {
				municao--;
				double angle = 0;
				int px = 0, py = 8;
				if(dir == right_dir) {
					px = 19;
					angle = Math.atan2(my - (this.getY()+py - Camera.y), mx - (this.getX()+px - Camera.x));
					drx = 1;
				}else if(dir == up_dir) {
					px = 19;
					angle = Math.atan2(my - (this.getY()+py - Camera.y), mx - (this.getX()+px - Camera.x));
					drx = 1;
				}else if(dir == down_dir) {
					px = 19;
					angle = Math.atan2(my - (this.getY()+py - Camera.y), mx - (this.getX()+px - Camera.x));
					drx = 1;
				}else{
					px = -10;
					angle = Math.atan2(my - (this.getY()+py - Camera.y), mx - (this.getX()+px - Camera.x));
					drx = -1;
				}
				double dx = Math.cos(angle), dy = Math.sin(angle);
				
				BulletShoot shoot = new BulletShoot(this.getX()+px,this.getY()+py,3, 3, null, dx, dy);
				Game.bullets.add(shoot);
			}
		}
		
		if(life <= 0) {
			//Game over
			life = 0;
			Game.gameState = "GAME_OVER";
		}
		
		updateCamera();
				
	}
	
	public void updateCamera() {
		//Colocar a camera no centro do personagem
		Camera.x = Camera.clamp(getX() - (Game.WIDTH/2),0,World.WIDTH*16 - Game.WIDTH);//o clamp limita a camera para nao aparecer a parte preta q nao é mapa
		Camera.y = Camera.clamp(getY() - (Game.HEIGHT/2),0,World.HEIGHT*16 - Game.HEIGHT);//O World ta em tiles precisa ser convertido prar pixel, por isso multiplica por 16

	}
	
	public void checkCollidionGun() {
		for(int i = 0; i < Game.entities.size(); i++) {
			Entities atual = Game.entities.get(i);
			if(atual instanceof Weapon) {
				if(Entities.isColidding(this, atual)) {
					arma = true;
					municao+=1000;
					Game.entities.remove(i);
				}
			}
		}
	}
	
	public void checkCollidionAmmo() {
		for(int i = 0; i < Game.entities.size(); i++) {
			Entities atual = Game.entities.get(i);
			if(atual instanceof Bullet) {
				if(Entities.isColidding(this, atual)) {
					municao+=1000;
					Game.entities.remove(i);
				}
			}
		}
	}
	
	public void checkCollisionLifePack() {
		for(int i = 0; i < Game.entities.size(); i++) {
			Entities atual = Game.entities.get(i);
			if(atual instanceof LifePack) {
				if(Entities.isColidding(this, atual)) {
					if(life < 100) {
						life+=10;
						Game.entities.remove(i);
					}
					
					if(life >= 100) {
						life = 100;
					}
					return;
				}
			}
		}
	}
	 
	public void render(Graphics g) {
		if(!isDamage) {
			if(dir == right_dir) {
				g.drawImage(rightPlayer[index], this.getX()- Camera.x,this.getY()-Camera.y-z, null);
				if(arma){
					//Desenhar arma para direita
					g.drawImage(Entities.GUN_RIGHT, this.getX()+9-Camera.x, this.getY()+2-Camera.y-z, null);
				}
			}else if(dir == left_dir) {
				g.drawImage(leftPlayer[index], this.getX()-Camera.x,this.getY()-Camera.y-z, null);
				if(arma) {
					//Desenhar arma para esquerda
					g.drawImage(Entities.GUN_LEFT, this.getX()-9-Camera.x, this.getY()+2-Camera.y-z, null);
				}
			}
			if(dir == up_dir) {
				if(arma){
					//Desenhar arma para direita
					g.drawImage(Entities.GUN_RIGHT, this.getX()+9-Camera.x, this.getY()+2-Camera.y-z, null);
				}
				g.drawImage(upPlayer[index], this.getX()-Camera.x,this.getY()-Camera.y-z, null);
			}else if(dir == down_dir) {
				g.drawImage(downPlayer[index], this.getX()-Camera.x,this.getY()-Camera.y-z, null);
				if(arma){
					//Desenhar arma para direita
					g.drawImage(Entities.GUN_RIGHT, this.getX()+9-Camera.x, this.getY()+2-Camera.y-z, null);
				}
			}
		}else {
			g.drawImage(playerDamage, this.getX()-Camera.x, this.getY()-Camera.y-z, null);
			if(arma) {
				if(dir == left_dir) {
					g.drawImage(gunLeftDamage, this.getX()-9-Camera.x, this.getY()+2-Camera.y-z, null);
				}else {
					g.drawImage(gunRightDamage, this.getX()+9-Camera.x, this.getY()+2-Camera.y-z, null);
				}
			}
		}
		if(isJumping) {
			g.setColor(Color.black);
			g.fillOval(this.getX()-Camera.x+8, this.getY()-Camera.y+16, 8,8);
		}
		//g.setColor(Color.red);
		//g.fillRect(this.getX()+maskx-Camera.x, this.getY()+masky-Camera.y, 16,16);
	}
}
