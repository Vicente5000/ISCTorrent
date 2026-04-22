package Messages;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Scanner;

public class FileBlockRequestMessage implements Serializable{

	private int offset;
	private int length;
	private String hash;

	public FileBlockRequestMessage(int offset, int length, String hash) throws NoSuchAlgorithmException {
		this.offset = offset;
		this.length = length;
		this.hash = hash;
	}

	public int getOffset() {
		return offset;
	}

	public int getLength() {
		return length;
	}

	public String getHash() {
		return hash;
	}

	
	

}
