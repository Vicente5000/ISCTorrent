package Messages;

import java.io.Serializable;
import java.net.InetAddress;

public class WordSearchMessage implements Serializable{

	private String wordSearch;
	private InetAddress address;
	private int porto;
	
	public WordSearchMessage(String wordSearch, InetAddress address, int porto) {
		this.wordSearch = wordSearch;
		this.address = address;
		this.porto = porto;
	}

	public String getWordSearch() {
		return wordSearch;
	}

	public InetAddress getAddress() {
		return address;
	}

	public int getPorto() {
		return porto;
	}
	
	
}
