package Messages;

import java.io.IOException;
import java.io.Serializable;
import java.net.InetAddress;
import java.net.Socket;

public class FileSearchResult implements Serializable{
	private WordSearchMessage request;
	private String hash;
	private String filename;
	private int size;
	private InetAddress address;
	private int port;

	public FileSearchResult(WordSearchMessage request, String hash, String filename, int size, InetAddress ip, int port) {
		this.request = request;
		this.hash = hash;
		this.filename = filename;
		this.size = size;
		this.address = ip;
		this.port = port;
	}

	public WordSearchMessage getRequest() {
		return request;
	}

	public String getHash() {
		return hash;
	}

	public String getFilename() {
		return filename;
	}

	public int getSize() {
		return size;
	}

	public InetAddress getAddress() {
		return address;
	}

	public int getPort() {
		return port;
	}

	@Override
	public String toString() {
		try {
			String temp = (new Socket(address, port)).toString();
			return filename + " - " + temp;
		} catch (IOException e) {
		}
		return filename; 
	}

}
