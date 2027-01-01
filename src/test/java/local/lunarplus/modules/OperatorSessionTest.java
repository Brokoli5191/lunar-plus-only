package local.lunarplus.modules;

import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.server.permissions.PermissionSet;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OperatorSessionTest {
    @Test void noAccessBeforeAnOperatorGrant() {
        assertFalse(OperatorSession.authorized(null));
        assertFalse(OperatorSession.authorized(PermissionSet.NO_PERMISSIONS));
        assertFalse(OperatorSession.authorized(LevelBasedPermissionSet.MODERATOR));
    }

    @Test void serverRoleIsRechecked() {
        assertTrue(OperatorSession.authorized(LevelBasedPermissionSet.GAMEMASTER));
        assertTrue(OperatorSession.authorized(LevelBasedPermissionSet.ADMIN));
        assertTrue(OperatorSession.authorized(LevelBasedPermissionSet.OWNER));
        assertFalse(OperatorSession.authorized(PermissionSet.NO_PERMISSIONS));
    }
}
