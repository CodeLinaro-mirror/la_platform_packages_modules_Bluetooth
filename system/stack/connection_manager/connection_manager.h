/******************************************************************************
 *
 *  Copyright 2018 The Android Open Source Project
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at:
 *
 *  http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 *
 *  Changes from Qualcomm Technologies, Inc. are provided under the following license:
 *  Copyright (c) Qualcomm Technologies, Inc. and/or its subsidiaries.
 *  SPDX-License-Identifier: BSD-3-Clause-Clear
 *
 ******************************************************************************/

#pragma once

#include <set>

#include "ble_address_with_type.h"
#include "types/raw_address.h"

/* Must be provided by stack to connection manager, so it can dump nice client names in dumpsys */
std::string get_client_name(uint8_t gatt_if);

/* connection_manager takes care of all the low-level details of LE connection
 * initiation. It accept requests from multiple subsystems to connect to
 * devices, and multiplex them into acceptlist add/remove, and scan parameter
 * changes.
 *
 * There is no code for app_id generation. GATT clients use their GATT_IF, and
 * L2CAP layer uses CONN_MGR_ID_L2CAP as fixed app_id. In case any further
 * subsystems also use connection_manager, we should consider adding a proper
 * mechanism for app_id generation.
 */
namespace connection_manager {

using tAPP_ID = uint8_t;

/* Mark device as using targeted announcements.
 *
 * @return true if device added to the list, false otherwise */
bool background_connect_targeted_announcement_add(tAPP_ID app_id, const RawAddress& address);

/* Add a background connect request.
 *
 * @return true if device added to the list, false otherwise */
#ifdef TARGET_QCOM_IOT_BT_EXT
bool background_connect_add(tAPP_ID app_id, const RawAddress& address, uint8_t pa_handle = 0x01,
                            uint8_t subevent = 0xFF, uint8_t filter_policy = 0x01);
#else
bool background_connect_add(tAPP_ID app_id, const RawAddress& address);
#endif

/* Remove a background connection request.
 *
 * @return true if the request is removed, false otherwise.
 */
bool background_connect_remove(tAPP_ID app_id, const RawAddress& address);

bool remove_unconditional(const RawAddress& address);

void reset(bool after_reset);

void on_app_deregistered(tAPP_ID app_id);
void on_connection_complete(const RawAddress& address);

/* Notify connection manager that an LE ACL link came up. Clears
 * is_in_accept_list to mirror the HCI state: the controller removes the device
 * from the Filter Accept List on connect, and this call synchronises the
 * software flag. A post-disconnect background_connect_add will therefore
 * correctly call ACL_AcceptLeConnectionFrom and issue LE Extended Create
 * Connection regardless of the disconnect reason (including cascaded
 * GATT_CONN_TIMEOUT from a spurious duplicate-connection attempt). */
void on_le_link_up(const RawAddress& address);

/* Notify connection manager that an LE ACL link went down (real disconnect,
 * not connection timeout). Belt-and-suspenders fallback: on_le_link_up()
 * already clears is_in_accept_list at connect time, so in the normal path
 * this is a no-op. Still guards edge cases where on_le_link_up was not
 * reached.
 * Must NOT be called for connection timeouts: direct_connect_remove already
 * re-adds the device to the HCI Filter Accept List in that path. */
void on_le_link_down(const RawAddress& address);

std::set<tAPP_ID> get_apps_connecting_to(const RawAddress& remote_bda);

/* Add a direct connect request.
 *
 * @return true if device added to the list, false otherwise */
#ifdef TARGET_QCOM_IOT_BT_EXT
bool direct_connect_add(tAPP_ID app_id, const RawAddress& address,
                        tBLE_ADDR_TYPE addr_type = BLE_ADDR_PUBLIC,
                        uint8_t pa_handle = 0x01, uint8_t subevent = 0xFF, uint8_t filter_policy = 0x01);
#else
bool direct_connect_add(tAPP_ID app_id, const RawAddress& address,
                        tBLE_ADDR_TYPE addr_type = BLE_ADDR_PUBLIC);
#endif
/* Remove a direct connection request.
 *
 * @return true if the request is removed, false otherwise.
 */
bool direct_connect_remove(tAPP_ID app_id, const RawAddress& address,
                           bool connection_timeout = false);

void dump(int fd);

/* This callback will be executed when direct connect attempt fails due to
 * timeout. It must be implemented by users of connection_manager */
void on_connection_timed_out(uint8_t app_id, const RawAddress& address);
void on_connection_timed_out_from_shim(const RawAddress& address);

bool is_background_connection(const RawAddress& address);

}  // namespace connection_manager
