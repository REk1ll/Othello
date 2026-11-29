package com.othello.view;

import com.othello.backend.Posizione;
import com.othello.backend.Pedina;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;
import javafx.beans.binding.Bindings;
import javafx.scene.Cursor;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

/** Scacchiera quadrata con grafica e pedine della skin selezionata. */
public final class OthelloBoardView extends StackPane {
    private static final int SIZE = 8;
    private static final double PLAY_AREA_INSET = 0.065;

    private final ImageView background = new ImageView();
    private final GridPane cells = new GridPane();
    private final StackPane[][] squares = new StackPane[SIZE][SIZE];
    private final ImageView[][] pieces = new ImageView[SIZE][SIZE];
    private final Circle[][] hints = new Circle[SIZE][SIZE];
    private final Set<Posizione> legalMoves = new HashSet<>();
    private Pedina[][] position;
    private Consumer<Posizione> moveHandler = ignored -> { };
    private BoardSkinManager.Skin skin;
    private Image blackPieceImage;
    private Image whitePieceImage;

    public OthelloBoardView() {
        setMinSize(280, 280);
        setPrefSize(600, 600);
        background.setPreserveRatio(true);
        background.setSmooth(true);
        cells.setMinSize(0, 0);
        cells.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        cells.setMouseTransparent(false);
        for (int i = 0; i < SIZE; i++) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(100.0 / SIZE);
            column.setHgrow(Priority.ALWAYS);
            cells.getColumnConstraints().add(column);

            RowConstraints row = new RowConstraints();
            row.setPercentHeight(100.0 / SIZE);
            row.setVgrow(Priority.ALWAYS);
            cells.getRowConstraints().add(row);
        }
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                StackPane square = new StackPane();
                square.setMinSize(0, 0);
                square.setCursor(Cursor.HAND);
                final Posizione p = new Posizione(row, col);
                square.setOnMouseClicked(event -> moveHandler.accept(p));
                ImageView piece = new ImageView();
                piece.setPreserveRatio(true);
                piece.setSmooth(true);
                piece.fitWidthProperty().bind(Bindings.min(square.widthProperty(), square.heightProperty()).multiply(0.86));
                piece.fitHeightProperty().bind(Bindings.min(square.widthProperty(), square.heightProperty()).multiply(0.86));
                piece.setVisible(false);
                Circle hint = new Circle();
                hint.radiusProperty().bind(Bindings.min(square.widthProperty(), square.heightProperty()).multiply(0.09));
                hint.setFill(Color.rgb(244, 229, 150, 0.88));
                hint.setVisible(false);
                square.getChildren().addAll(piece, hint);
                pieces[row][col] = piece;
                hints[row][col] = hint;
                squares[row][col] = square;
                cells.add(square, col, row);
            }
        }
        getChildren().addAll(background, cells);
        setSkin(skin);
    }

    public void setSkin(BoardSkinManager.Skin skin) {
        if (this.skin == skin) return;
        this.skin = skin;
        background.setImage(new Image(skin.boardImage(), true));
        blackPieceImage = new Image(skin.blackPiece(), true);
        whitePieceImage = new Image(skin.whitePiece(), true);
        render(position, legalMoves, moveHandler);
    }

    public void render(Pedina[][] position, Collection<Posizione> legalMoves,
                       Consumer<Posizione> moveHandler) {
        this.position = position;
        Set<Posizione> nextLegalMoves = new HashSet<>(legalMoves);
        this.legalMoves.clear();
        this.legalMoves.addAll(nextLegalMoves);
        this.moveHandler = moveHandler == null ? ignored -> { } : moveHandler;

        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                StackPane square = squares[row][col];
                ImageView pieceImage = pieces[row][col];
                Circle hint = hints[row][col];
                if (position == null) {
                    pieceImage.setVisible(false);
                    hint.setVisible(false);
                    continue;
                }

                Pedina piece = position[row][col];
                if (piece == Pedina.NERA || piece == Pedina.BIANCA) {
                    pieceImage.setImage(piece == Pedina.NERA ? blackPieceImage : whitePieceImage);
                    pieceImage.setVisible(true);
                    hint.setVisible(false);
                } else {
                    pieceImage.setVisible(false);
                    hint.setVisible(this.legalMoves.contains(new Posizione(row, col)));
                }
            }
        }
        requestLayout();
    }

    @Override
    protected void layoutChildren() {
        double side = Math.max(0, Math.min(getWidth(), getHeight()));
        double x = (getWidth() - side) / 2;
        double y = (getHeight() - side) / 2;

        background.setFitWidth(side);
        background.setFitHeight(side);
        background.relocate(x, y);

        double inset = side * PLAY_AREA_INSET;
        cells.resizeRelocate(x + inset, y + inset, side - inset * 2, side - inset * 2);
    }

    @Override protected double computeMinWidth(double height) { return 280; }
    @Override protected double computeMinHeight(double width) { return 280; }
    @Override protected double computePrefWidth(double height) { return 600; }
    @Override protected double computePrefHeight(double width) { return 600; }
}
