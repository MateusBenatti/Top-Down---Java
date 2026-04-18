package com.benatti.world;

import java.awt.Graphics;
import java.awt.image.BufferedImage;

import com.benatti.main.Game;

public class Tile {

	public static BufferedImage TILE_FLOOR = Game.spritesheet.getSprite(0, 0, 16, 16);
	public static BufferedImage TILE_WALL = Game.spritesheet.getSprite(16, 0, 16, 16);
	public static BufferedImage TILE_WALL2 = Game.spritesheet.getSprite(16, 64, 16, 16);
	public static BufferedImage TILE_FLOOR2 = Game.spritesheet.getSprite(0, 64, 16, 16);
	
	protected BufferedImage sprite;
	protected int x,y;
	
	public boolean show = false;
	
	public Tile(int x, int y, BufferedImage sprite) {
		this.x = x;
		this.y = y;
		this.sprite = sprite;
	}
	
	public void render(Graphics g) {
		//if(show) {
			g.drawImage(sprite, x-Camera.x, y-Camera.y, null);
		//}
	}

}
