package Aux;

import Messages.FileSearchResult;

import java.util.ArrayList;

public class ListHelp {

		private int count = 1;
		private String name;
		private String hash;

		public ListHelp(String name, String hash) {
			this.name = name;
			this.hash = hash;
		}

		@Override
		public String toString() {
			return name + " <" + count + ">";
		}

		public int getCount() {
			return count;
		}

		public void incrementCount() {
			count += 1;
		}

		public String getHash() {
			return hash;
		}

		public static ArrayList<ListHelp> create(FileSearchResult[] results) {
			ArrayList<ListHelp> res = new ArrayList<ListHelp>();
			for (FileSearchResult e : results) {
				int temp = check(res, e.getHash());
				if (temp >= 0)
					res.get(temp).incrementCount();
				else
					res.add(new ListHelp(e.getFilename(), e.getHash()));
			}
			return res;
		}

		private static int check(ArrayList<ListHelp> lh, String hash) {
			for (int i = 0; i != lh.size(); i++)
				if (lh.get(i).getHash().equals(hash))
					return i;
			return -1;
		}

	}