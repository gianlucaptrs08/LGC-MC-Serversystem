//Created by Christopher at 21.05.2024
package eu.lotusgc.mc.misc;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Base64;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.io.BukkitObjectInputStream;

import com.comphenix.protocol.utility.StreamSerializer;

public class InventoryUtils {
	
	public static String toBase64(Inventory inventory) {
		return itemStackArrayToBase64(inventory.getContents());
	}
	
	public static Inventory fromBase64(String data) throws IOException {
		ItemStack[] items = itemStackArrayFromBase64(data);
		Inventory inventory = Bukkit.getServer().createInventory(null, items.length);
		inventory.setContents(items);
		return inventory;
	}
	
	public static String itemStackArrayToBase64(ItemStack[] items) throws IllegalStateException {
		try {
			ItemStack[] copy = new ItemStack[items.length];
			for (int i = 0; i < items.length; i++) {
				copy[i] = (items[i] == null) ? ItemStack.empty() : items[i];
			}
			return Base64.getEncoder().encodeToString(ItemStack.serializeItemsAsBytes(copy));
		} catch (Exception e) {
			throw new IllegalStateException("Unable to save item stacks.", e);
		}
	}
	
	public static ItemStack[] itemStackArrayFromBase64(String data) throws IOException {
		byte[] bytes;
		try {
			bytes = Base64.getMimeDecoder().decode(data);
		} catch (IllegalArgumentException e) {
			throw new IOException("Unable to decode item stacks.", e);
		}
		if (bytes.length > 1 && (bytes[0] & 0xFF) == 0xAC && (bytes[1] & 0xFF) == 0xED) {
			//data saved before the switch to paper (java serialization)
			return legacyItemStackArrayFromBytes(bytes);
		}
		try {
			return ItemStack.deserializeItemsFromBytes(bytes);
		} catch (Exception e) {
			throw new IOException("Unable to decode item stacks.", e);
		}
	}
	
	@SuppressWarnings("deprecation")
	private static ItemStack[] legacyItemStackArrayFromBytes(byte[] bytes) throws IOException {
		try (BukkitObjectInputStream dataInput = new BukkitObjectInputStream(new ByteArrayInputStream(bytes))) {
			ItemStack[] items = new ItemStack[dataInput.readInt()];
			for (int i = 0; i < items.length; i++) {
				items[i] = (ItemStack) dataInput.readObject();
			}
			return items;
		} catch (ClassNotFoundException e) {
			throw new IOException("Unable to decode class type.", e);
		}
	}
	
	public static String saveModdedStacksData(ItemStack[] itemStacks) {
	    StringBuilder stringBuilder = new StringBuilder();
	    for (int i = 0; i < itemStacks.length; i++)
	    {
	      if (i > 0) {
	        stringBuilder.append(";");
	      }
	      if ((itemStacks[i] != null) && (itemStacks[i].getType() != Material.AIR)) {
	        try
	        {
	          stringBuilder.append(StreamSerializer.getDefault().serializeItemStack(itemStacks[i]));
	        }
	        catch (IOException e)
	        {
	          e.printStackTrace();
	        }
	      }
	    }
	    String string = stringBuilder.toString();
	    return string;
	  }
	
	public static ItemStack[] restoreModdedStacks(String string) {
	    String[] strings = string.split(";");
	    ItemStack[] itemStacks = new ItemStack[strings.length];
	    for (int i = 0; i < strings.length; i++) {
	      if (!strings[i].equals("")) {
	        try
	        {
	          itemStacks[i] = StreamSerializer.getDefault().deserializeItemStack(strings[i]);
	        }
	        catch (Exception e)
	        {
	          e.printStackTrace();
	        }
	      }
	    }
	    return itemStacks;
	  }

}

