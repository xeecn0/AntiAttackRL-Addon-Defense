package com.xeecn0.aatrl.addon.defense;
import org.bukkit.plugin.java.JavaPlugin;
import com.relatev.minecraft.antiattack.common.manager.ConfigManager;
public final class DefenseAddon extends JavaPlugin {
 private static DefenseAddon instance; private CPGModule module;
 public static DefenseAddon getInstance(){ return instance; }
 @Override public void onEnable(){
  instance=this;
  try { ConfigManager.getManager().setDefaultPath("CPGModule.enable", true); }
  catch(Throwable ex){ getLogger().severe("AATRL config initialization failed: "+ex.getMessage()); getServer().getPluginManager().disablePlugin(this); return; }
  module=new CPGModule(); getLogger().info("AntiAttackRL addon enabled.");
 }
 @Override public void onDisable(){ if(module!=null){ module.shutdown(); module=null; } instance=null; }
}
