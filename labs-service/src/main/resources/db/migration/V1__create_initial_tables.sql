CREATE TABLE tracks (
    track_id UUID PRIMARY KEY,
    title VARCHAR(120) NOT NULL,
    slug VARCHAR(255) NOT NULL UNIQUE,
    description TEXT NOT NULL,
    language VARCHAR(255) NOT NULL
);

CREATE TABLE modules (
    module_id UUID PRIMARY KEY,
    title VARCHAR(120) NOT NULL,
    slug VARCHAR(255) NOT NULL,
    description TEXT,
    order_index INTEGER NOT NULL,
    track_id UUID NOT NULL,
    CONSTRAINT fk_modules_track FOREIGN KEY (track_id) REFERENCES tracks(track_id) ON DELETE CASCADE,
    CONSTRAINT uk_modules_track_slug UNIQUE (track_id, slug)
);

CREATE TABLE exercises (
    exercise_id UUID PRIMARY KEY,
    title VARCHAR(120) NOT NULL,
    slug VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    starter_code TEXT NOT NULL,
    test_code TEXT NOT NULL,
    difficulty VARCHAR(255) NOT NULL,
    order_index INTEGER NOT NULL,
    module_id UUID NOT NULL,
    CONSTRAINT fk_exercises_module FOREIGN KEY (module_id) REFERENCES modules(module_id) ON DELETE CASCADE,
    CONSTRAINT uk_exercises_module_slug UNIQUE (module_id, slug)
);

CREATE TABLE exercises_completions (
    completions_id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    completed BOOLEAN NOT NULL DEFAULT FALSE,
    exercise_id UUID NOT NULL,
    CONSTRAINT fk_exercises_completions_exercise FOREIGN KEY (exercise_id) REFERENCES exercises(exercise_id) ON DELETE CASCADE,
    CONSTRAINT uk_exercises_completions_user_exercise UNIQUE (user_id, exercise_id)
);
