package com.frontier_silicon.components.multiroom;

import com.frontier_silicon.components.connection.AfterConnectionNodesSetter;
import com.frontier_silicon.components.multiroom.MultiroomOperation;
import com.frontier_silicon.components.multiroom.MultiroomOperationResult;
import com.frontier_silicon.loggerlib.FsLogger;
import com.frontier_silicon.loggerlib.LogLevel;
import com.google.devtools.build.android.desugar.runtime.ThrowableExtension;
import java.util.List;

public class MultiroomOperationsQueueExecutor {
    private static final long WAIT_DEVICE_LIST_ALL_STABILIZE_MS = 2000;
    private MultiroomGroupManager mMultiroomManager = MultiroomGroupManager.getInstance();
    private List<MultiroomOperation> mOperationsList;

    public MultiroomOperationsQueueExecutor(List<MultiroomOperation> operationsList) {
        this.mOperationsList = operationsList;
    }

    /* JADX INFO: finally extract failed */
    public MultiroomOperationResult execute() {
        MultiroomOperationResult operationResult = null;
        this.mMultiroomManager.setOperationInProgress(true);
        try {
            for (MultiroomOperation operation : this.mOperationsList) {
                operationResult = executeOperation(operation);
                if (operation.mOperationType == MultiroomOperation.MultiroomGroupEditOperation.CREATE_GROUP && operationResult.mOperationResult == MultiroomOperationResult.OperationResult.SUCCESS) {
                    updateOperationsGroupId(operationResult);
                }
                boolean isCriticalError = false;
                switch (operationResult.mOperationResult) {
                    case CREATE_GROUP_ERR:
                    case ADD_CLIENT_MAX_CLIENT_ERR:
                    case TIMEOUT_ERR:
                    case DIFFERENT_MR_VERSION_ERR:
                    case MR_NOT_SUPPORTED_ERR:
                    case STREAMABLE_MODE_NEEDED_ERR:
                        isCriticalError = true;
                        continue;
                }
                if (isCriticalError) {
                    this.mMultiroomManager.setOperationInProgress(false);
                    Thread.sleep(WAIT_DEVICE_LIST_ALL_STABILIZE_MS);
                    MultiroomRescanUtil.getInstance().rescanMultiroomDevicesAndGroups(false);
                    dispose();
                    return operationResult;
                }
            }
            this.mMultiroomManager.setOperationInProgress(false);
            try {
                Thread.sleep(WAIT_DEVICE_LIST_ALL_STABILIZE_MS);
            } catch (InterruptedException e) {
                ThrowableExtension.printStackTrace(e);
            }
            MultiroomRescanUtil.getInstance().rescanMultiroomDevicesAndGroups(false);
            dispose();
            return operationResult;
        } catch (Throwable th) {
            this.mMultiroomManager.setOperationInProgress(false);
            throw th;
        }
    }

    private void updateOperationsGroupId(MultiroomOperationResult operationResult) {
        String newGroupId = operationResult.mDevice.mGroupId;
        for (MultiroomOperation op : this.mOperationsList) {
            op.mGroupId = newGroupId;
        }
    }

    private MultiroomOperationResult executeOperation(MultiroomOperation operation) {
        MultiroomOperationResult operationResult = new MultiroomOperationResult();
        operationResult.mOperationResult = MultiroomOperationResult.OperationResult.SUCCESS;
        FsLogger.log(">>>>> Executing " + operation);
        if (operation.mOperationType == MultiroomOperation.MultiroomGroupEditOperation.CREATE_GROUP) {
            return executeCreateGroupOperation(operation);
        }
        if (operation.mOperationType == MultiroomOperation.MultiroomGroupEditOperation.ADD_REMOVE_SPEAKER_TO_FROM_GROUP) {
            return executeAddOrRemoveClientOperation(operation);
        }
        if (operation.mOperationType == MultiroomOperation.MultiroomGroupEditOperation.DESTROY_GROUP) {
            return this.mMultiroomManager.destroyGroup(operation.mGroupId);
        }
        return operationResult;
    }

    private MultiroomOperationResult executeAddOrRemoveClientOperation(MultiroomOperation operation) {
        MultiroomGroupModel group;
        MultiroomOperationResult operationResult = new MultiroomOperationResult();
        operationResult.mOperationResult = MultiroomOperationResult.OperationResult.ADD_CLIENT_ERR;
        MultiroomDeviceModel device = this.mMultiroomManager.getDeviceByUdn(operation.mMultiroomDeviceUDN);
        if (device != null) {
            device.mOldGroupId = operation.mOldGroupId;
            if (operation.mGroupId.equals("")) {
                group = new MultiroomGroupModel();
                group.mGroupId = "";
                group.mGroupName = "";
                group.mNumClients = 0;
            } else {
                group = getGroup(operation.mGroupId, operation.mGroupName);
            }
            if (group != null) {
                if (operation.mTransportOptimisation != null) {
                    AfterConnectionNodesSetter.setTransportOptimisationSync(device.mRadio, operation.mTransportOptimisation);
                }
                return this.mMultiroomManager.addDeviceToGroup(device, group);
            }
            FsLogger.log("Group not found " + operation, LogLevel.Error);
            operationResult.mOperationResult = MultiroomOperationResult.OperationResult.ADD_CLIENT_ERR;
            return operationResult;
        }
        FsLogger.log("Device not found " + operation, LogLevel.Error);
        return operationResult;
    }

    private MultiroomOperationResult executeCreateGroupOperation(MultiroomOperation operation) {
        MultiroomOperationResult operationResult = new MultiroomOperationResult();
        operationResult.mOperationResult = MultiroomOperationResult.OperationResult.CREATE_GROUP_ERR;
        MultiroomDeviceModel device = this.mMultiroomManager.getDeviceByUdn(operation.mMultiroomDeviceUDN);
        if (device != null) {
            device.mOldGroupId = operation.mOldGroupId;
            MultiroomGroupModel group = prepareNewGroup(operation);
            if (group != null) {
                return this.mMultiroomManager.addDeviceToGroup(device, group);
            }
            FsLogger.log("Prepare new group error " + operation, LogLevel.Error);
            operationResult.mOperationResult = MultiroomOperationResult.OperationResult.CREATE_GROUP_ERR;
            return operationResult;
        }
        FsLogger.log("Device not found " + operation, LogLevel.Error);
        return operationResult;
    }

    private MultiroomGroupModel prepareNewGroup(MultiroomOperation operation) {
        if (!MultiroomGroupManager.TEMP_GROUP_ID.equals(operation.mGroupId)) {
            return null;
        }
        MultiroomGroupModel group = new MultiroomGroupModel();
        group.mGroupId = operation.mGroupId;
        group.mGroupName = operation.mGroupName;
        return group;
    }

    private MultiroomGroupModel getGroup(String groupId, String groupName) {
        MultiroomGroupModel group = this.mMultiroomManager.findGroup(groupId);
        if (group == null || group.mGroupId == null || group.mGroupName == null || !group.mGroupId.equalsIgnoreCase(groupId) || !group.mGroupName.equals(groupName)) {
            return null;
        }
        MultiroomGroupModel groupCopy = new MultiroomGroupModel();
        groupCopy.mGroupId = group.mGroupId;
        groupCopy.mGroupName = group.mGroupName;
        groupCopy.mNumClients = group.mNumClients;
        return groupCopy;
    }

    private void dispose() {
        this.mMultiroomManager = null;
        this.mOperationsList = null;
    }
}
