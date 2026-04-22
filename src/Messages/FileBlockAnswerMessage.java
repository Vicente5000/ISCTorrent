package Messages;

import java.io.Serializable;

public class FileBlockAnswerMessage implements Serializable, Comparable {

	private int offset;
	private byte[] fileContent;

	public FileBlockAnswerMessage(int offset, byte[] fileContent) {
		this.offset = offset;
		this.fileContent = fileContent;
	}

	public int getOffset() {
		return offset;
	}
	
	public byte[] getFileContent() {
		return fileContent;
	}

	@Override
	public String toString() {
		return "" + offset;
	}

	@Override
	public int compareTo(Object o) {
		return offset - ((FileBlockAnswerMessage) o).getOffset();
	}
}
