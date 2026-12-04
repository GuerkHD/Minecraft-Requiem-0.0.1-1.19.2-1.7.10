package net.guerkhd.minecraftrequiem.stand;

import net.guerkhd.minecraftrequiem.entity.StandEntity;
import net.guerkhd.minecraftrequiem.networking.ModMessages;
import net.guerkhd.minecraftrequiem.networking.packet.StandDataSyncS2CPacket;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

public class PlayerStand
{
    private boolean standUser = false;
    private boolean standActive = false;
    private int standID;
    private boolean bomb;
    private double maxY;
    @Nullable private StandEntity standEntity; // transient: nicht in saveNBTData, nicht in copyFrom
    //SNIPPET:C1
    private long nextAbility; // ebenfalls transient: eine Sekunde muss keinen Relog überleben
    public long getNextAbility() { return nextAbility; }
    public void setNextAbility(long nextAbility) { this.nextAbility = nextAbility; }
    //END
    //ID 0 = The World
    //ID 1 = D4C
    //ID 2 = Magicians Red
    //ID 3 = C-Moon
    //ID 4 = Weather Report
    //ID 5 = Echos Act 3
    //ID 6 = Highway To Hell
    //ID 7 = Killer Queen
    //ID 8 = King Crimson
    //ID 9 = Green Day

    public boolean getStandUser()
    {
        return standUser;
    }
    public void makeStandUser()
    {
        this.standUser = true;
    }
    public void undoStandUser()
    {
        this.standUser = false;
    }

    public boolean getStandActive()
    {
        return standActive;
    }
    public void activateStand()
    {
        this.standActive = true;
    }
    public void deactivateStand()
    {
        this.standActive = false;
    }

    public int getStandID()
    {
        return standID;
    }
    public void setStandID(int standID)
    {
        this.standID = standID;
    }

    public boolean getBomb()
    {
        return bomb;
    }
    public void setBomb(boolean bomb)
    {
        this.bomb = bomb;
    }

    public double getMaxY()
    {
        return maxY;
    }
    public void setMaxY(double maxY)
    {
        this.maxY = maxY;
    }

    public StandType getStandType() { return StandType.byId(standID); }

    @Nullable public StandEntity getStandEntity() { return standEntity; }
    public void setStandEntity(@Nullable StandEntity standEntity) { this.standEntity = standEntity; }

    public void sync(ServerPlayer player)
    {
        ModMessages.sendToPlayer(new StandDataSyncS2CPacket(standUser, standActive, standID, bomb, maxY), player);
    }

    public void copyFrom(PlayerStand source)
    {
        this.standUser = source.standUser;
        this.standActive = source.standActive;
        this.standID = source.standID;
        this.bomb = source.bomb;
        this.maxY = source.maxY;
    }

    public void saveNBTData(CompoundTag nbt)
    {
        nbt.putBoolean("standUser", standUser);
        nbt.putBoolean("standActive", standActive);
        nbt.putInt("standID", standID);
        nbt.putBoolean("bomb", bomb);
        nbt.putDouble("maxY", maxY);
    }

    public void loadNBTData(CompoundTag nbt)
    {
        standUser = nbt.getBoolean("standUser");
        standActive = nbt.getBoolean("standActive");
        standID = nbt.getInt("standID");
        bomb = nbt.getBoolean("bomb");
        maxY = nbt.getDouble("maxY");
    }
}
