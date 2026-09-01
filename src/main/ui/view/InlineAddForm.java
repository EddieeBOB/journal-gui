package ui.view;

import javafx.beans.binding.Bindings;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

// An add form that expands in place instead of opening a modal dialog.
//
// The submit button stays disabled while the name is blank, which replaces the
// old "name cannot be empty" warning popup with validation the user sees before
// they commit rather than after.
public class InlineAddForm extends VBox {

    // Receives a completed submission. Rating is 0 for forms without a rating row.
    public interface Submission {
        void submit(String name, String description, int rating);
    }

    private final TextField nameField = new TextField();
    private final TextField descriptionField = new TextField();
    private final StarRatingControl ratingControl = new StarRatingControl(20);
    private final Submission onSubmit;

    // EFFECTS: builds a collapsed-by-default form; withRating adds a star row
    public InlineAddForm(String namePrompt, String submitLabel, boolean withRating, Submission onSubmit) {
        this.onSubmit = onSubmit;

        getStyleClass().add("inline-form");
        setSpacing(8);

        nameField.setPromptText(namePrompt);
        nameField.getStyleClass().add("form-field");
        descriptionField.setPromptText("Description (optional)");
        descriptionField.getStyleClass().add("form-field");

        Button submit = new Button(submitLabel);
        submit.getStyleClass().add("primary-button");
        submit.setDefaultButton(false);
        submit.disableProperty().bind(Bindings.createBooleanBinding(
                () -> nameField.getText().trim().isEmpty(), nameField.textProperty()));
        submit.setOnAction(event -> fire());

        Button cancel = new Button("Cancel");
        cancel.getStyleClass().add("ghost-button");
        cancel.setOnAction(event -> collapse());

        nameField.setOnAction(event -> {
            if (!nameField.getText().trim().isEmpty()) {
                fire();
            }
        });
        descriptionField.setOnAction(event -> {
            if (!nameField.getText().trim().isEmpty()) {
                fire();
            }
        });

        getChildren().addAll(nameField, descriptionField);

        if (withRating) {
            ratingControl.setEditable(true);
            Label ratingLabel = new Label("Rating");
            ratingLabel.getStyleClass().add("form-label");
            HBox ratingRow = new HBox(10, ratingLabel, ratingControl);
            ratingRow.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            getChildren().add(ratingRow);
        }

        HBox actions = new HBox(8, submit, cancel);
        HBox.setHgrow(nameField, Priority.ALWAYS);
        getChildren().add(actions);

        setVisible(false);
        setManaged(false);
    }

    // MODIFIES: this
    // EFFECTS: hands the entered values to the submission callback and resets
    private void fire() {
        onSubmit.submit(nameField.getText().trim(), descriptionField.getText().trim(),
                (int) Math.round(ratingControl.getValue()));
        collapse();
    }

    // MODIFIES: this
    // EFFECTS: reveals the form and puts the caret in the name field
    public void expand() {
        setVisible(true);
        setManaged(true);
        nameField.requestFocus();
    }

    // MODIFIES: this
    // EFFECTS: clears and hides the form
    public void collapse() {
        nameField.clear();
        descriptionField.clear();
        ratingControl.setValue(0);
        setVisible(false);
        setManaged(false);
    }

    public boolean isExpanded() {
        return isVisible();
    }

    // MODIFIES: this
    // EFFECTS: expands the form if collapsed, collapses it if expanded
    public void toggle() {
        if (isExpanded()) {
            collapse();
        } else {
            expand();
        }
    }
}
