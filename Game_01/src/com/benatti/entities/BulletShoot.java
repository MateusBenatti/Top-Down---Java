package com.benatti.entities;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import com.benatti.main.Game;
import com.benatti.world.Camera;
import com.benatti.world.World;

public class BulletShoot extends Entities{
	
	private double dx,dy;
	private double speed = 4;
	public static BufferedImage[] bulletsprite;
	private int life = 25, curLife = 0;

	public BulletShoot(int x, int y, int width, int height, BufferedImage sprite, double dx, double dy) {
		super(x, y, width, height, sprite);
		bulletsprite = new BufferedImage[2];
		bulletsprite[0] = Game.spritesheet.getSprite(148, 22, 7, 3);
		bulletsprite[1] = Game.spritesheet.getSprite(148, 26, 7, 3);
		this.dx = dx;
		this.dy = dy;
	}
	
	public void tick() {
		if(World.isFreeDynamic((int)(x+(dx*speed)), (int)(y+(dy*speed)), 7, 3)) {//Se nao colid com nada atira
			x+=dx*speed;
			y+=dy*speed;
		}else {//se bater na parede ou inimigo destroi
			Game.bullets.remove(this);
			//Gerando Particulas
			World.generateParticles(70, (int)x, (int)y);//Primiero valor é quantas particulas vao ser geradas
			return;
		}
		//Destruir bala pra nao existir sempre
		curLife++;
		if(life == curLife) {
			Game.bullets.remove(this);
			return;
		}
	}
	
	public void render(Graphics g) {
		if(Game.player.drx == 1) {
				g.drawImage(bulletsprite[0], this.getX()-Camera.x,this.getY()-Camera.y, null);
			
		}else if(Game.player.drx == -1) {
			g.drawImage(bulletsprite[1], this.getX()-Camera.x,this.getY()-Camera.y, null);
		}

	}
	
}
