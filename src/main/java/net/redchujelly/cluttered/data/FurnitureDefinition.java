package net.redchujelly.cluttered.data;

public class FurnitureDefinition {

    private String type;
    private int[] shape;
    private float seatOffset;
    private int lightLevel;
    private int storageRows;
    private String mapColor;
    private int maxPart;
    private int[][][] multiblockShape;


    public String getType(){return type;}
    public void setType(String type ){this.type = type;}

    public int[] getShape(){return shape;}
    public void setShape(int[] shape){this.shape = shape;}

    public float getSeatOffset(){return seatOffset;}
    public void setSeatOffset(float seatOffset){this.seatOffset = seatOffset;}

    public int getLightLevel(){return lightLevel;}
    public void setLightLevel(int lightLevel){this.lightLevel=lightLevel;}

    public int getStorageRows(){return storageRows;}
    public void setStorageRows(int storageRows){this.storageRows = storageRows;}

    public String getMapColor(){return mapColor;}
    public void setMapColor(String mapColor){this.mapColor = mapColor;}

    public int getMaxPart(){return maxPart;}
    public void setMaxPart(int maxPart){this.maxPart = maxPart;}

    public int[][][] getMultiblockShape(){return multiblockShape;}
    public void setMultiblockShape(int[][][] multiblockShape){this.multiblockShape = multiblockShape;}

}