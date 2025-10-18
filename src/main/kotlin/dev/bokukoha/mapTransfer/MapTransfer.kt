package dev.bokukoha.mapTransfer

import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.command.Command
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.MapMeta
import org.bukkit.plugin.java.JavaPlugin

class MapTransfer : JavaPlugin() {

    override fun onEnable() {
        // Plugin startup logic

        logger.info("MapTransfer enabled!")
    }

    override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {

        if (sender !is Player) {
            sender.sendMessage("This command can only be executed by a player.")
            return true
        }

        if (args.isEmpty()) {
            sender.sendMessage("Usage: /maptransfer <map_name>")
            return true
        }

        val targetWorldName = args[0]
        val targetWorld = server.getWorld(targetWorldName)
        if (targetWorld == null) {
            sender.sendMessage("World '$targetWorldName' does not exist.")
            return true
        }

        val item = sender.inventory.itemInMainHand
        if (item.type.toString() != "FILLED_MAP") {
            sender.sendMessage("You must hold a filled map in your main hand to transfer it.")
            return true
        }

        val mapMeta = item.itemMeta as? MapMeta
        val mapView = mapMeta?.mapView
        if (mapView == null) {
            sender.sendMessage("The item in your main hand is not a valid filled map.")
            return true
        }

        sender.sendMessage("Transferring map ID $mapView to world '$targetWorldName'...")

        try {
            Bukkit.dispatchCommand(
                Bukkit.getConsoleSender(),
                "mvtp ${sender.name} $targetWorldName"
            )
        } catch (e: Exception) {
            sender.sendMessage("An error occurred while transferring the map: ${e.message}")
            return true
        }

        Bukkit.getScheduler().runTaskLater(this, Runnable {

            if (sender.inventory.firstEmpty() == -1) {
                sender.sendMessage("Your inventory is full. Instead the transferred map has been dropped at your location.")

                val droppedMap = ItemStack(Material.FILLED_MAP)
                val droppedMapMeta = droppedMap.itemMeta as? MapMeta
                droppedMapMeta?.mapView = mapView
                droppedMap.itemMeta = droppedMapMeta

                sender.world.dropItemNaturally(sender.location, droppedMap)
            } else {
                val newMap = ItemStack(Material.FILLED_MAP)
                val newMapMeta = newMap.itemMeta as? MapMeta
                newMapMeta?.mapView = mapView
                newMap.itemMeta = newMapMeta

                sender.inventory.addItem(newMap)
                sender.sendMessage("The transferred map has been added to your inventory.")
            }
        }, 40L)

        return true
    }
}
