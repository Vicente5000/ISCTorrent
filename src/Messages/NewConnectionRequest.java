package Messages;

import java.io.IOException;
import java.io.Serializable;
import java.net.InetAddress;
import java.net.Socket;

public class NewConnectionRequest implements Serializable {
	
	private InetAddress address;
	private int port;
	
	public NewConnectionRequest(InetAddress address, int port) {
		super();
		this.address = address;
		this.port = port;
	}
	
	@Override
	public String toString() {
		try {
			return (new Socket(address, port).toString());
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return "";
	}
}
