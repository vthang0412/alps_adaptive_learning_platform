package com.alps.learningpath;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class LearningPathProgressUnitTest {

    @Test
    void emptyGoalsHasZeroPercentProgress() {
        LearningPath path = new LearningPath();
        assertThat(path.calculateProgressPercent()).isEqualTo(0.0);
    }

    @Test
    void calculatesPartialAndFullCompletionAccurately() {
        LearningPath path = new LearningPath();
        LearningGoal g1 = new LearningGoal();
        g1.setStatus(GoalStatus.COMPLETED);
        LearningGoal g2 = new LearningGoal();
        g2.setStatus(GoalStatus.IN_PROGRESS);
        LearningGoal g3 = new LearningGoal();
        g3.setStatus(GoalStatus.PENDING);

        path.addGoal(g1);
        path.addGoal(g2);
        path.addGoal(g3);

        assertThat(path.calculateProgressPercent()).isEqualTo(33.33);

        g2.setStatus(GoalStatus.COMPLETED);
        g3.setStatus(GoalStatus.COMPLETED);
        assertThat(path.calculateProgressPercent()).isEqualTo(100.0);
    }
}

