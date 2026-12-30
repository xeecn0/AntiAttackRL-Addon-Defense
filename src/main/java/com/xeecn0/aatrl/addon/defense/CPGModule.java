package com.xeecn0.aatrl.addon.defense;
import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.*;
import com.relatev.minecraft.antiattack.common.module.RootModule;
import java.io.*; import java.util.*; import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Bukkit; import org.bukkit.entity.Player; import org.bukkit.event.*; import org.bukkit.event.inventory.*; import org.bukkit.event.player.PlayerQuitEvent;
/** Container packet checks hosted by AATRL. Cancels suspicious traffic; never bans or kicks. */
public final class CPGModule extends RootModule implements Listener {
 private final Map<UUID,RateWindow> rates=new ConcurrentHashMap<UUID,RateWindow>(); private ProtocolManager protocol; private PacketAdapter adapter; private File logFile;
 @Override public void registerListener(){
  final DefenseAddon plugin=DefenseAddon.getInstance(); if(plugin==null||!plugin.isEnabled()) return;
  Bukkit.getPluginManager().registerEvents(this,plugin); logFile=new File(plugin.getDataFolder(),"attacks.log"); if(!logFile.getParentFile().exists()) logFile.getParentFile().mkdirs();
  protocol=ProtocolLibrary.getProtocolManager(); adapter=new PacketAdapter(plugin,ListenerPriority.HIGHEST,PacketType.Play.Client.WINDOW_CLICK,PacketType.Play.Client.SET_CREATIVE_SLOT){
   @Override public void onPacketReceiving(PacketEvent event){ if(event==null||event.getPlayer()==null)return; Player p=event.getPlayer();
    if(event.getPacketType().equals(PacketType.Play.Client.WINDOW_CLICK)) checkWindowClick(event,p); else if(getBoolean("creative-slot-guard",false)) checkCreativeSlot(event,p);
   }
  }; protocol.addPacketListener(adapter);
 }
 private boolean getBoolean(String k,boolean d){ Boolean v=getCfg(k); return v==null?d:v.booleanValue(); }
 private int getInt(String k,int d){ Integer v=getCfg(k); return v==null?d:v.intValue(); }
 private void checkWindowClick(PacketEvent e,Player p){ int slot; try{slot=e.getPacket().getIntegers().read(1);}catch(Throwable ex){e.setCancelled(true);record(p,"WINDOW_CLICK unreadable slot field");return;}
  if(slot<getInt("absolute-min-slot",-999)||slot>getInt("absolute-max-slot",200)){e.setCancelled(true);record(p,"WINDOW_CLICK out-of-range slot "+slot);return;}
  if(getBoolean("rate-limit-window-click",true)&&rateLimited(p)){e.setCancelled(true);record(p,"WINDOW_CLICK rate limit exceeded");}
 }
 private void checkCreativeSlot(PacketEvent e,Player p){try{int slot=e.getPacket().getIntegers().read(0);if(slot<getInt("creative-min-slot",-1)||slot>getInt("creative-max-slot",45)){e.setCancelled(true);record(p,"SET_CREATIVE_SLOT out-of-range slot "+slot);}}catch(Throwable ex){e.setCancelled(true);record(p,"SET_CREATIVE_SLOT unreadable slot field");}}
 private boolean rateLimited(Player p){long now=System.currentTimeMillis();RateWindow w=rates.get(p.getUniqueId());if(w==null||now-w.startedAt>=1000L){rates.put(p.getUniqueId(),new RateWindow(now,1));return false;}w.count++;return w.count>Math.max(1,getInt("max-window-clicks-per-second",30));}
 @EventHandler(ignoreCancelled=true) public void onInventoryClick(InventoryClickEvent e){int slot=e.getRawSlot();if(slot<getInt("absolute-min-slot",-999)||slot>getInt("absolute-max-slot",200)){e.setCancelled(true);if(e.getWhoClicked() instanceof Player)record((Player)e.getWhoClicked(),"Bukkit inventory click out-of-range slot "+slot);}}
 @EventHandler(ignoreCancelled=true) public void onInventoryDrag(InventoryDragEvent e){for(Integer slot:e.getRawSlots())if(slot<getInt("absolute-min-slot",-999)||slot>getInt("absolute-max-slot",200)){e.setCancelled(true);if(e.getWhoClicked() instanceof Player)record((Player)e.getWhoClicked(),"Bukkit inventory drag out-of-range slot "+slot);return;}}
 @EventHandler public void onQuit(PlayerQuitEvent e){rates.remove(e.getPlayer().getUniqueId());}
 private void record(Player p,String reason){String line="[CPG] "+p.getName()+" ("+p.getUniqueId()+"): "+reason;DefenseAddon plugin=DefenseAddon.getInstance();if(plugin!=null)plugin.getLogger().warning(line);if(getBoolean("log-to-file",true)&&logFile!=null){try(FileWriter w=new FileWriter(logFile,true)){w.write(System.currentTimeMillis()+" "+line+System.lineSeparator());}catch(IOException ex){if(plugin!=null)plugin.getLogger().warning("Log write failed: "+ex.getMessage());}}}
 public void shutdown(){if(protocol!=null&&adapter!=null){protocol.removePacketListener(adapter);adapter=null;}rates.clear();}
 private static final class RateWindow{final long startedAt;int count;RateWindow(long t,int c){startedAt=t;count=c;}}
}
