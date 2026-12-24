package compx202.assignmenttwo;

import android.widget.ImageView;

/**
 * One hole of the 3x3 game board.
 *
 * <p>A mole knows its position, the {@link ImageView} that represents the
 * hole on screen, and whether it is currently showing. Changing the visible
 * state also swaps the image between the empty hole and the mole so that
 * callers never have to touch the drawable resources themselves.</p>
 */
public class Mole {

    /** Position on the board, from 0 (top-left) to 8 (bottom-right). */
    private final int index;

    /** The view that draws this hole. */
    private final ImageView imageView;

    /** True while the mole is up and can be whacked. */
    private boolean isVisible;

    /**
     * Creates a hidden mole for one hole.
     *
     * @param index     position on the board, 0 to 8
     * @param imageView the view that draws the hole
     */
    public Mole(int index, ImageView imageView) {
        this.index = index;
        this.imageView = imageView;
        this.isVisible = false;
        this.imageView.setImageResource(R.drawable.img_without_mole);
    }

    /**
     * @return this mole's position on the board
     */
    public int getIndex() {
        return index;
    }

    /**
     * @return the view that draws this hole
     */
    public ImageView getImageView() {
        return imageView;
    }

    /**
     * @return true while the mole is showing
     */
    public boolean isVisible() {
        return isVisible;
    }

    /**
     * Shows or hides the mole and updates the hole image to match.
     *
     * @param visible true to pop the mole up, false to leave an empty hole
     */
    public void setVisible(boolean visible) {
        isVisible = visible;
        imageView.setImageResource(visible
                ? R.drawable.img_with_mole
                : R.drawable.img_without_mole);
    }
}
