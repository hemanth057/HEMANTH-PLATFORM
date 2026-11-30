
package in.stonedelivery.order.busbooking;

public class BusSeatView {

    private String seatNumber;
    private int row;
    private int column;
    private String seatType;
    private String deck;
    private String status;

    public BusSeatView() {
    }

    public BusSeatView(
            String seatNumber,
            int row,
            int column,
            String seatType,
            String deck,
            String status) {

        this.seatNumber = seatNumber;
        this.row = row;
        this.column = column;
        this.seatType = seatType;
        this.deck = deck;
        this.status = status;
    }

    public String getSeatNumber() { return seatNumber; }
    public int getRow() { return row; }
    public int getColumn() { return column; }
    public String getSeatType() { return seatType; }
    public String getDeck() { return deck; }
    public String getStatus() { return status; }

    public void setSeatNumber(String value) { seatNumber = value; }
    public void setRow(int value) { row = value; }
    public void setColumn(int value) { column = value; }
    public void setSeatType(String value) { seatType = value; }
    public void setDeck(String value) { deck = value; }
    public void setStatus(String value) { status = value; }
}
