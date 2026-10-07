package os.abuyahya.habit.groups.domain

import os.abuyahya.habit.errors.DomainException

/** Also for groups the user isn't in: non-members can't even learn that a group exists. */
class GroupNotFoundException : DomainException("Group not found")

/** No group has this code (or it was typed wrong). */
class InvalidInviteCodeException : DomainException("No group has this invite code")

class GroupFullException(maxMembers: Int) : DomainException("This group is full ($maxMembers members)")
