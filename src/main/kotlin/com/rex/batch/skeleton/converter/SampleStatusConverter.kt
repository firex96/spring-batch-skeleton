package com.rex.batch.skeleton.converter

import com.rex.batch.skeleton.enums.SampleStatus
import com.rex.batch.skeleton.enums.StringEnumUtil

class SampleStatusConverter : AbstractStringEnumConverter<SampleStatus>(nullable = false, fromValue = StringEnumUtil::fromValue)